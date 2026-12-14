import { useFocusEffect, useRouter } from 'expo-router';
import { useCallback, useState } from 'react';
import { FlatList, StyleSheet, View } from 'react-native';

import { QuestionCard } from '@/src/components/QuestionCard';
import { Button, Chip, EmptyState, Screen, Title } from '@/src/components/ui';
import { listQuestions } from '@/src/db/repos/questions';
import type { Mastery, Subject, WrongQuestion } from '@/src/types';
import { SUBJECT_LABELS } from '@/src/types';
import { colors } from '@/src/theme/colors';

export default function QuestionsScreen() {
  const router = useRouter();
  const [items, setItems] = useState<WrongQuestion[]>([]);
  const [subject, setSubject] = useState<Subject | 'all'>('all');
  const [mastery, setMastery] = useState<Mastery | 'all'>('all');

  const load = useCallback(async () => {
    const rows = await listQuestions({ subject, mastery });
    setItems(rows);
  }, [subject, mastery]);

  useFocusEffect(
    useCallback(() => {
      load();
    }, [load])
  );

  return (
    <Screen style={{ paddingBottom: 0 }}>
      <View style={styles.header}>
        <Title>错题本</Title>
        <Button label="录入" onPress={() => router.push('/question/new')} />
      </View>

      <View style={styles.filters}>
        <Chip label="全部" active={subject === 'all'} onPress={() => setSubject('all')} />
        {(Object.keys(SUBJECT_LABELS) as Subject[]).map((s) => (
          <Chip
            key={s}
            label={SUBJECT_LABELS[s]}
            active={subject === s}
            color={colors[s]}
            onPress={() => setSubject(s)}
          />
        ))}
      </View>
      <View style={styles.filters}>
        <Chip label="掌握度不限" active={mastery === 'all'} onPress={() => setMastery('all')} />
        <Chip label="未掌握" active={mastery === 0} onPress={() => setMastery(0)} />
        <Chip label="半掌握" active={mastery === 1} onPress={() => setMastery(1)} />
        <Chip label="已掌握" active={mastery === 2} onPress={() => setMastery(2)} />
      </View>

      <FlatList
        data={items}
        keyExtractor={(item) => String(item.id)}
        contentContainerStyle={{ paddingBottom: 24, paddingTop: 8 }}
        ListEmptyComponent={<EmptyState title="还没有错题" hint="点右上角「录入」开始吧" />}
        renderItem={({ item }) => (
          <QuestionCard item={item} onPress={() => router.push(`/question/${item.id}`)} />
        )}
      />
    </Screen>
  );
}

const styles = StyleSheet.create({
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  filters: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
    marginBottom: 8,
  },
});
