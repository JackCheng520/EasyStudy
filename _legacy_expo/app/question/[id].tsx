import { useLocalSearchParams, useRouter } from 'expo-router';
import { useCallback, useState } from 'react';
import { Alert, Image, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useFocusEffect } from 'expo-router';
import dayjs from 'dayjs';

import { Button, Screen, Title } from '@/src/components/ui';
import { getQuestion, softDeleteQuestion } from '@/src/db/repos/questions';
import type { WrongQuestion } from '@/src/types';
import { MASTERY_LABELS, SUBJECT_LABELS } from '@/src/types';
import { colors } from '@/src/theme/colors';

export default function QuestionDetailScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const router = useRouter();
  const [item, setItem] = useState<WrongQuestion | null>(null);

  const load = useCallback(async () => {
    const q = await getQuestion(Number(id));
    setItem(q);
  }, [id]);

  useFocusEffect(
    useCallback(() => {
      load();
    }, [load])
  );

  if (!item) {
    return (
      <Screen>
        <Title>未找到错题</Title>
      </Screen>
    );
  }

  const onDelete = () => {
    Alert.alert('删除错题', '确定删除这道错题吗？', [
      { text: '取消', style: 'cancel' },
      {
        text: '删除',
        style: 'destructive',
        onPress: async () => {
          await softDeleteQuestion(item.id);
          router.back();
        },
      },
    ]);
  };

  return (
    <Screen>
      <ScrollView contentContainerStyle={{ paddingBottom: 40 }}>
        <View style={styles.badgeRow}>
          <View style={[styles.badge, { backgroundColor: colors[item.subject] }]}>
            <Text style={styles.badgeText}>{SUBJECT_LABELS[item.subject]}</Text>
          </View>
          <Text style={styles.meta}>{MASTERY_LABELS[item.mastery]}</Text>
        </View>

        {item.imageUri ? (
          <Image source={{ uri: item.imageUri }} style={styles.image} resizeMode="cover" />
        ) : null}

        <Text style={styles.stem}>{item.stem}</Text>

        {item.correctAnswer ? (
          <Text style={styles.line}>
            <Text style={styles.label}>正确答案：</Text>
            {item.correctAnswer}
          </Text>
        ) : null}
        {item.studentAnswer ? (
          <Text style={styles.line}>
            <Text style={styles.label}>错误答案：</Text>
            {item.studentAnswer}
          </Text>
        ) : null}
        {item.mistakeNote ? (
          <Text style={styles.line}>
            <Text style={styles.label}>错因：</Text>
            {item.mistakeNote}
          </Text>
        ) : null}
        {item.knowledgeTags.length ? (
          <Text style={styles.line}>
            <Text style={styles.label}>知识点：</Text>
            {item.knowledgeTags.join('、')}
          </Text>
        ) : null}
        <Text style={styles.line}>
          <Text style={styles.label}>下次复习：</Text>
          {dayjs(item.nextReviewAt).format('YYYY-MM-DD')}
        </Text>

        <View style={styles.actions}>
          <Button
            label="举一反三"
            onPress={() => router.push(`/practice/${item.id}`)}
          />
          <Button
            label="编辑"
            variant="secondary"
            onPress={() => router.push({ pathname: '/question/edit', params: { id: String(item.id) } })}
          />
          <Button label="删除" variant="danger" onPress={onDelete} />
        </View>
      </ScrollView>
    </Screen>
  );
}

const styles = StyleSheet.create({
  badgeRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  badge: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 999,
  },
  badgeText: { color: '#fff', fontWeight: '700' },
  meta: { color: colors.inkMuted, fontWeight: '600' },
  image: {
    width: '100%',
    height: 220,
    borderRadius: 14,
    marginBottom: 14,
    backgroundColor: colors.border,
  },
  stem: {
    fontSize: 20,
    lineHeight: 30,
    color: colors.ink,
    fontWeight: '600',
    marginBottom: 16,
  },
  line: {
    fontSize: 16,
    lineHeight: 24,
    color: colors.ink,
    marginBottom: 8,
  },
  label: {
    color: colors.inkMuted,
    fontWeight: '700',
  },
  actions: {
    marginTop: 24,
    gap: 10,
  },
});
