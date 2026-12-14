import { useLocalSearchParams, useRouter } from 'expo-router';
import { useEffect, useState } from 'react';
import { Alert, StyleSheet, Text, View } from 'react-native';

import { Button, EmptyState, Field, Screen, Title } from '@/src/components/ui';
import { getQuestion } from '@/src/db/repos/questions';
import {
  applyPracticeOutcome,
  createPracticeSet,
  savePracticeAnswer,
} from '@/src/db/repos/practice';
import { AiError, generateSimilarQuestions, gradeAnswer } from '@/src/services/ai/client';
import type { SimilarQuestion, WrongQuestion } from '@/src/types';
import { colors } from '@/src/theme/colors';

type SessionItem = SimilarQuestion & {
  itemId: number;
  userAnswer?: string;
  isCorrect?: boolean;
  feedback?: string;
};

export default function PracticeScreen() {
  const { questionId } = useLocalSearchParams<{ questionId: string }>();
  const router = useRouter();
  const [source, setSource] = useState<WrongQuestion | null>(null);
  const [items, setItems] = useState<SessionItem[]>([]);
  const [index, setIndex] = useState(0);
  const [answer, setAnswer] = useState('');
  const [loading, setLoading] = useState(true);
  const [grading, setGrading] = useState(false);
  const [finished, setFinished] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    (async () => {
      try {
        const q = await getQuestion(Number(questionId));
        if (!q) {
          setError('找不到原错题');
          setLoading(false);
          return;
        }
        setSource(q);
        const generated = await generateSimilarQuestions(q);
        const { setId, itemIds } = await createPracticeSet(q.id, generated);
        void setId;
        setItems(
          generated.map((g, i) => ({
            ...g,
            itemId: itemIds[i],
          }))
        );
      } catch (e) {
        const msg =
          e instanceof AiError
            ? e.message
            : e instanceof Error
              ? e.message
              : '生成练习失败';
        setError(msg);
      } finally {
        setLoading(false);
      }
    })();
  }, [questionId]);

  const current = items[index];

  const onSubmit = async () => {
    if (!current || !answer.trim()) {
      Alert.alert('请先作答');
      return;
    }
    setGrading(true);
    try {
      const result = await gradeAnswer({
        stem: current.stem,
        correctAnswer: current.answer,
        userAnswer: answer.trim(),
      });
      await savePracticeAnswer({
        itemId: current.itemId,
        userAnswer: answer.trim(),
        isCorrect: result.isCorrect,
      });
      const nextItems = [...items];
      nextItems[index] = {
        ...current,
        userAnswer: answer.trim(),
        isCorrect: result.isCorrect,
        feedback: result.feedback,
      };
      setItems(nextItems);
    } catch (e) {
      Alert.alert('批改失败', e instanceof Error ? e.message : '未知错误');
    } finally {
      setGrading(false);
    }
  };

  const onNext = async () => {
    if (index + 1 >= items.length) {
      const allCorrect = items.every((it) => it.isCorrect === true);
      if (source) {
        await applyPracticeOutcome(source.id, allCorrect);
      }
      setFinished(true);
      return;
    }
    setIndex(index + 1);
    setAnswer('');
  };

  if (loading) {
    return (
      <Screen>
        <Title>正在出题…</Title>
        <Text style={styles.hint}>AI 正在根据错题生成 3 道相似练习</Text>
      </Screen>
    );
  }

  if (error) {
    return (
      <Screen>
        <EmptyState title="无法开始练习" hint={error} />
        <Button label="去设置 API" onPress={() => router.push('/(tabs)/settings')} />
        <View style={{ height: 10 }} />
        <Button label="返回" variant="ghost" onPress={() => router.back()} />
      </Screen>
    );
  }

  if (finished) {
    const correctCount = items.filter((i) => i.isCorrect).length;
    return (
      <Screen>
        <EmptyState
          title="练习完成"
          hint={`答对 ${correctCount} / ${items.length} 道。结果已回写掌握度。`}
        />
        <Button label="返回错题" onPress={() => router.back()} />
      </Screen>
    );
  }

  if (!current) {
    return (
      <Screen>
        <EmptyState title="没有练习题" />
      </Screen>
    );
  }

  return (
    <Screen>
      <Text style={styles.progress}>第 {index + 1} / {items.length} 题</Text>
      <Text style={styles.stem}>{current.stem}</Text>

      {current.isCorrect === undefined ? (
        <>
          <Field
            label="你的答案"
            value={answer}
            onChangeText={setAnswer}
            multiline
            placeholder="写下答案"
          />
          <Button label="提交批改" onPress={onSubmit} loading={grading} />
        </>
      ) : (
        <View style={[styles.result, current.isCorrect ? styles.ok : styles.bad]}>
          <Text style={styles.resultTitle}>{current.isCorrect ? '正确' : '再练练'}</Text>
          <Text style={styles.resultBody}>{current.feedback}</Text>
          {!current.isCorrect ? (
            <Text style={styles.resultBody}>参考：{current.answer}</Text>
          ) : null}
          {current.explanation ? (
            <Text style={styles.explain}>解析：{current.explanation}</Text>
          ) : null}
          <View style={{ height: 12 }} />
          <Button label={index + 1 >= items.length ? '完成' : '下一题'} onPress={onNext} />
        </View>
      )}
    </Screen>
  );
}

const styles = StyleSheet.create({
  progress: {
    color: colors.inkMuted,
    fontWeight: '600',
    marginBottom: 10,
  },
  stem: {
    fontSize: 20,
    lineHeight: 30,
    fontWeight: '600',
    color: colors.ink,
    marginBottom: 16,
  },
  hint: {
    marginTop: 10,
    color: colors.inkMuted,
  },
  result: {
    borderRadius: 14,
    padding: 14,
    borderWidth: 1,
  },
  ok: {
    backgroundColor: colors.primarySoft,
    borderColor: colors.primary,
  },
  bad: {
    backgroundColor: colors.dangerSoft,
    borderColor: colors.danger,
  },
  resultTitle: {
    fontSize: 18,
    fontWeight: '800',
    color: colors.ink,
    marginBottom: 6,
  },
  resultBody: {
    fontSize: 16,
    lineHeight: 24,
    color: colors.ink,
  },
  explain: {
    marginTop: 8,
    fontSize: 14,
    color: colors.inkMuted,
    lineHeight: 20,
  },
});
