import { useFocusEffect, useRouter } from 'expo-router';
import { useCallback, useState } from 'react';
import { StyleSheet, Text, View } from 'react-native';

import { Button, Card, Screen, Subtitle, Title } from '@/src/components/ui';
import { listDayReviewQueue, listQuestions, listWeekReviewQueue } from '@/src/db/repos/questions';
import { getSettings } from '@/src/db/repos/settings';
import { colors } from '@/src/theme/colors';

export default function HomeScreen() {
  const router = useRouter();
  const [childName, setChildName] = useState('同学');
  const [dayCount, setDayCount] = useState(0);
  const [weekCount, setWeekCount] = useState(0);
  const [total, setTotal] = useState(0);

  useFocusEffect(
    useCallback(() => {
      let alive = true;
      (async () => {
        const [settings, day, week, all] = await Promise.all([
          getSettings(),
          listDayReviewQueue(),
          listWeekReviewQueue(),
          listQuestions(),
        ]);
        if (!alive) return;
        setChildName(settings.childName);
        setDayCount(day.length);
        setWeekCount(week.length);
        setTotal(all.length);
      })();
      return () => {
        alive = false;
      };
    }, [])
  );

  return (
    <Screen>
      <Title>错题本</Title>
      <Subtitle>
        你好，{childName}！今天有 {dayCount} 道待复习。
      </Subtitle>

      <View style={styles.stats}>
        <Card style={styles.statCard}>
          <Text style={styles.statNum}>{dayCount}</Text>
          <Text style={styles.statLabel}>今日待复习</Text>
        </Card>
        <Card style={styles.statCard}>
          <Text style={styles.statNum}>{weekCount}</Text>
          <Text style={styles.statLabel}>本周可练</Text>
        </Card>
        <Card style={styles.statCard}>
          <Text style={styles.statNum}>{total}</Text>
          <Text style={styles.statLabel}>错题总数</Text>
        </Card>
      </View>

      <View style={styles.actions}>
        <Button label="拍照 / 录入错题" onPress={() => router.push('/question/new')} />
        <Button
          label={`今日复习${dayCount ? `（${dayCount}）` : ''}`}
          variant="secondary"
          onPress={() => router.push({ pathname: '/review/session', params: { mode: 'day' } })}
          disabled={dayCount === 0}
        />
        <Button
          label="打开错题列表 · 举一反三"
          variant="ghost"
          onPress={() => router.push('/(tabs)/questions')}
        />
      </View>
    </Screen>
  );
}

const styles = StyleSheet.create({
  stats: {
    flexDirection: 'row',
    gap: 10,
    marginTop: 24,
    marginBottom: 28,
  },
  statCard: {
    flex: 1,
    alignItems: 'center',
    paddingVertical: 18,
  },
  statNum: {
    fontSize: 28,
    fontWeight: '800',
    color: colors.primary,
  },
  statLabel: {
    marginTop: 6,
    fontSize: 13,
    color: colors.inkMuted,
    fontWeight: '600',
  },
  actions: {
    gap: 12,
  },
});
