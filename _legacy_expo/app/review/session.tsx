import { useLocalSearchParams, useRouter } from 'expo-router';
import { useEffect, useMemo, useState } from 'react';
import { Image, StyleSheet, Text, View } from 'react-native';

import { Button, EmptyState, Screen, Title } from '@/src/components/ui';
import { listDayReviewQueue, listWeekReviewQueue } from '@/src/db/repos/questions';
import { submitReview } from '@/src/db/repos/reviews';
import type { ReviewMode, WrongQuestion } from '@/src/types';
import { SUBJECT_LABELS } from '@/src/types';
import { colors } from '@/src/theme/colors';

export default function ReviewSessionScreen() {
  const { mode } = useLocalSearchParams<{ mode: ReviewMode }>();
  const router = useRouter();
  const reviewMode: ReviewMode = mode === 'week' ? 'week' : 'day';
  const [queue, setQueue] = useState<WrongQuestion[]>([]);
  const [index, setIndex] = useState(0);
  const [showAnswer, setShowAnswer] = useState(false);
  const [done, setDone] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      const list =
        reviewMode === 'week' ? await listWeekReviewQueue() : await listDayReviewQueue();
      setQueue(list);
      setLoading(false);
      if (list.length === 0) setDone(true);
    })();
  }, [reviewMode]);

  const current = queue[index];
  const progress = useMemo(
    () => (queue.length ? `${index + 1} / ${queue.length}` : '0 / 0'),
    [index, queue.length]
  );

  const onResult = async (result: 'again' | 'hard' | 'good') => {
    if (!current) return;
    await submitReview({ questionId: current.id, result, mode: reviewMode });
    const next = index + 1;
    if (next >= queue.length) {
      setDone(true);
      return;
    }
    setIndex(next);
    setShowAnswer(false);
  };

  if (loading) {
    return (
      <Screen>
        <Title>准备复习…</Title>
      </Screen>
    );
  }

  if (done || !current) {
    return (
      <Screen>
        <EmptyState
          title="本轮复习完成"
          hint={reviewMode === 'day' ? '今天的巩固结束啦' : '本周复习场已完成'}
        />
        <Button label="返回" onPress={() => router.back()} />
      </Screen>
    );
  }

  return (
    <Screen>
      <Text style={styles.progress}>
        {reviewMode === 'day' ? '今日' : '本周'}复习 · {progress}
      </Text>
      <View style={[styles.badge, { backgroundColor: colors[current.subject] }]}>
        <Text style={styles.badgeText}>{SUBJECT_LABELS[current.subject]}</Text>
      </View>

      {current.imageUri ? (
        <Image source={{ uri: current.imageUri }} style={styles.image} resizeMode="contain" />
      ) : null}

      <Text style={styles.stem}>{current.stem}</Text>

      {showAnswer ? (
        <View style={styles.answerBox}>
          <Text style={styles.answerLabel}>参考答案</Text>
          <Text style={styles.answer}>{current.correctAnswer || '（未填写）'}</Text>
          {current.mistakeNote ? (
            <Text style={styles.note}>错因：{current.mistakeNote}</Text>
          ) : null}
        </View>
      ) : (
        <Button label="显示答案" variant="secondary" onPress={() => setShowAnswer(true)} />
      )}

      {showAnswer ? (
        <View style={styles.actions}>
          <Button label="忘了" variant="danger" onPress={() => onResult('again')} />
          <Button label="模糊" variant="secondary" onPress={() => onResult('hard')} />
          <Button label="记得" onPress={() => onResult('good')} />
        </View>
      ) : null}
    </Screen>
  );
}

const styles = StyleSheet.create({
  progress: {
    color: colors.inkMuted,
    fontWeight: '600',
    marginBottom: 10,
  },
  badge: {
    alignSelf: 'flex-start',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 999,
    marginBottom: 12,
  },
  badgeText: { color: '#fff', fontWeight: '700' },
  image: {
    width: '100%',
    height: 160,
    marginBottom: 12,
    backgroundColor: colors.bgElevated,
    borderRadius: 12,
  },
  stem: {
    fontSize: 20,
    lineHeight: 30,
    color: colors.ink,
    fontWeight: '600',
    marginBottom: 18,
  },
  answerBox: {
    backgroundColor: colors.primarySoft,
    borderRadius: 14,
    padding: 14,
    marginBottom: 16,
    gap: 6,
  },
  answerLabel: {
    fontSize: 13,
    fontWeight: '700',
    color: colors.primary,
  },
  answer: {
    fontSize: 17,
    color: colors.ink,
    lineHeight: 24,
  },
  note: {
    fontSize: 14,
    color: colors.inkMuted,
  },
  actions: {
    gap: 10,
    marginTop: 8,
  },
});
