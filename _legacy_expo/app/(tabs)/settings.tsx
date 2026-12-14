import { useFocusEffect } from 'expo-router';
import { useCallback, useState } from 'react';
import { Alert, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';

import { Button, Field, Screen, Subtitle, Title } from '@/src/components/ui';
import { DEFAULT_SETTINGS, getApiKey, getSettings, saveSettings, setApiKey } from '@/src/db/repos/settings';
import type { AppSettings } from '@/src/types';
import { colors } from '@/src/theme/colors';

export default function SettingsScreen() {
  const [settings, setSettings] = useState<AppSettings>(DEFAULT_SETTINGS);
  const [apiKey, setApiKeyState] = useState('');
  const [saving, setSaving] = useState(false);

  useFocusEffect(
    useCallback(() => {
      (async () => {
        const [s, key] = await Promise.all([getSettings(), getApiKey()]);
        setSettings(s);
        setApiKeyState(key);
      })();
    }, [])
  );

  const onSave = async () => {
    setSaving(true);
    try {
      await setApiKey(apiKey.trim());
      await saveSettings(settings);
      Alert.alert('已保存', '设置已更新（API Key 保存在本机安全存储）。');
    } catch (e) {
      Alert.alert('保存失败', e instanceof Error ? e.message : '未知错误');
    } finally {
      setSaving(false);
    }
  };

  return (
    <Screen>
      <ScrollView keyboardShouldPersistTaps="handled" contentContainerStyle={{ paddingBottom: 40 }}>
        <Title>设置</Title>
        <Subtitle>配置 AI 接口与复习节奏。图片仅发送到你填写的模型服务。</Subtitle>

        <Field
          label="孩子昵称"
          value={settings.childName}
          onChangeText={(childName) => setSettings({ ...settings, childName })}
        />
        <Field
          label="API Base URL"
          value={settings.apiBase}
          onChangeText={(apiBase) => setSettings({ ...settings, apiBase })}
          autoCapitalize="none"
          placeholder="https://api.openai.com/v1 或兼容地址"
        />
        <Field
          label="API Key"
          value={apiKey}
          onChangeText={setApiKeyState}
          autoCapitalize="none"
          secureTextEntry
          placeholder="sk-..."
        />
        <Field
          label="视觉模型（识题）"
          value={settings.visionModel}
          onChangeText={(visionModel) => setSettings({ ...settings, visionModel })}
          autoCapitalize="none"
        />
        <Field
          label="文本模型（出题/批改）"
          value={settings.textModel}
          onChangeText={(textModel) => setSettings({ ...settings, textModel })}
          autoCapitalize="none"
        />

        <View style={styles.switchRow}>
          <View style={{ flex: 1 }}>
            <Text style={styles.switchLabel}>拍照后自动识题</Text>
            <Text style={styles.switchHint}>关闭后只保存图片，手动填写题干</Text>
          </View>
          <Switch
            value={settings.autoVision}
            onValueChange={(autoVision) => setSettings({ ...settings, autoVision })}
            trackColor={{ true: colors.primary }}
          />
        </View>

        <Text style={styles.section}>复习间隔（天）</Text>
        <Field
          label="忘了 → 几天后再练"
          value={String(settings.intervalAgainDays)}
          onChangeText={(v) =>
            setSettings({ ...settings, intervalAgainDays: Math.max(1, Number(v) || 1) })
          }
          keyboardType="number-pad"
        />
        <Field
          label="模糊 → 几天后再练"
          value={String(settings.intervalHardDays)}
          onChangeText={(v) =>
            setSettings({ ...settings, intervalHardDays: Math.max(1, Number(v) || 3) })
          }
          keyboardType="number-pad"
        />
        <Field
          label="记得 → 几天后再练"
          value={String(settings.intervalGoodDays)}
          onChangeText={(v) =>
            setSettings({ ...settings, intervalGoodDays: Math.max(1, Number(v) || 7) })
          }
          keyboardType="number-pad"
        />

        <Button label="保存设置" onPress={onSave} loading={saving} />
        <Text style={styles.privacy}>
          提示：可使用 OpenAI、通义千问等 OpenAI 兼容接口。不要把 Key 发给他人或提交到代码仓库。
        </Text>
      </ScrollView>
    </Screen>
  );
}

const styles = StyleSheet.create({
  switchRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    marginBottom: 18,
    backgroundColor: colors.bgElevated,
    borderRadius: 12,
    padding: 14,
    borderWidth: 1,
    borderColor: colors.border,
  },
  switchLabel: {
    fontSize: 16,
    fontWeight: '600',
    color: colors.ink,
  },
  switchHint: {
    fontSize: 13,
    color: colors.inkMuted,
    marginTop: 4,
  },
  section: {
    marginTop: 8,
    marginBottom: 10,
    fontSize: 16,
    fontWeight: '700',
    color: colors.ink,
  },
  privacy: {
    marginTop: 14,
    fontSize: 13,
    color: colors.inkSoft,
    lineHeight: 20,
  },
});
