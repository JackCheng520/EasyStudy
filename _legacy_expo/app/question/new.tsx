import * as ImagePicker from 'expo-image-picker';
import { useRouter } from 'expo-router';
import { useState } from 'react';
import { Alert, StyleSheet, View } from 'react-native';

import { QuestionForm, type QuestionFormValue } from '@/src/components/QuestionForm';
import { Button, Screen, Subtitle, Title } from '@/src/components/ui';
import { createQuestion } from '@/src/db/repos/questions';
import { getSettings } from '@/src/db/repos/settings';
import { AiError, extractQuestionFromImage } from '@/src/services/ai/client';
import { persistQuestionImage } from '@/src/services/images';

const emptyForm = (): QuestionFormValue => ({
  subject: 'math',
  stem: '',
  correctAnswer: '',
  studentAnswer: '',
  mistakeNote: '',
  knowledgeTags: '',
  imageUri: null,
});

export default function NewQuestionScreen() {
  const router = useRouter();
  const [form, setForm] = useState<QuestionFormValue>(emptyForm());
  const [source, setSource] = useState<'photo' | 'manual'>('manual');
  const [busy, setBusy] = useState(false);
  const [recognizing, setRecognizing] = useState(false);

  const pickImage = async (fromCamera: boolean) => {
    const permission = fromCamera
      ? await ImagePicker.requestCameraPermissionsAsync()
      : await ImagePicker.requestMediaLibraryPermissionsAsync();
    if (!permission.granted) {
      Alert.alert('需要权限', fromCamera ? '请允许使用相机' : '请允许访问相册');
      return;
    }

    const result = fromCamera
      ? await ImagePicker.launchCameraAsync({
          quality: 0.7,
          allowsEditing: true,
          aspect: [4, 3],
        })
      : await ImagePicker.launchImageLibraryAsync({
          quality: 0.7,
          allowsEditing: true,
          aspect: [4, 3],
          mediaTypes: ['images'],
        });

    if (result.canceled || !result.assets[0]) return;
    const uri = result.assets[0].uri;
    setSource('photo');
    setForm((prev) => ({ ...prev, imageUri: uri }));

    const settings = await getSettings();
    if (!settings.autoVision) return;

    setRecognizing(true);
    try {
      const extracted = await extractQuestionFromImage(uri);
      setForm((prev) => ({
        ...prev,
        subject: extracted.subject,
        stem: extracted.stem || prev.stem,
        correctAnswer: extracted.correctAnswer || prev.correctAnswer,
        knowledgeTags: extracted.knowledgeTags.join(', ') || prev.knowledgeTags,
        imageUri: uri,
      }));
    } catch (e) {
      const msg = e instanceof AiError ? e.message : '识题失败，请手动填写题干';
      Alert.alert('自动识题未成功', `${msg}\n图片已保留，可继续手写录入。`);
    } finally {
      setRecognizing(false);
    }
  };

  const onSave = async () => {
    if (!form.stem.trim()) {
      Alert.alert('请填写题干');
      return;
    }
    setBusy(true);
    try {
      let imageUri = form.imageUri;
      if (imageUri) {
        imageUri = await persistQuestionImage(imageUri);
      }
      const tags = form.knowledgeTags
        .split(/[,，]/)
        .map((t) => t.trim())
        .filter(Boolean);
      const q = await createQuestion({
        subject: form.subject,
        stem: form.stem,
        correctAnswer: form.correctAnswer,
        studentAnswer: form.studentAnswer,
        mistakeNote: form.mistakeNote,
        knowledgeTags: tags,
        imageUri,
        source,
      });
      router.replace(`/question/${q.id}`);
    } catch (e) {
      Alert.alert('保存失败', e instanceof Error ? e.message : '未知错误');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Screen>
      <Title>录入错题</Title>
      <Subtitle>{recognizing ? '正在识别题目…' : '拍照优先，也可直接打字。'}</Subtitle>

      <View style={styles.row}>
        <View style={{ flex: 1 }}>
          <Button label="拍照" onPress={() => pickImage(true)} disabled={recognizing} />
        </View>
        <View style={{ flex: 1 }}>
          <Button
            label="相册"
            variant="secondary"
            onPress={() => pickImage(false)}
            disabled={recognizing}
          />
        </View>
      </View>

      <QuestionForm
        value={form}
        onChange={(v) => {
          setSource((prev) => (prev === 'photo' ? 'photo' : 'manual'));
          setForm(v);
        }}
        onSubmit={onSave}
        submitLabel="保存错题"
        loading={busy || recognizing}
      />
    </Screen>
  );
}

const styles = StyleSheet.create({
  row: {
    flexDirection: 'row',
    gap: 10,
    marginVertical: 14,
  },
});
