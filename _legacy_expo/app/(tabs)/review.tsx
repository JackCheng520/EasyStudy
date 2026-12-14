import { useFocusEffect, useRouter } from 'expo-router';
import { useCallback, useState } from 'react';
import { StyleSheet, Text, View } from 'react-native';

import { Button, Card, Screen, Subtitle, Title } from '@/src/components/ui';
import { listDayReviewQueue, listWeekReviewQueue } from '@/src/db/repos/questions';
import { colors } from '@/src/theme/colors';

export default function ReviewHubScreen() {
  const router = useRouter();
  const [dayCount, setDayCount] = useState(0);
  const [weekCount, setWeekCount] = useState(0);

  useFocusEffect(
    useCallback(() => {
      let alive = true;
      (async () => {
        const [day, week] = await Promise.all([listDayReviewQueue(), listWeekReviewQueue()]);
        if (!alive) return;
        setDayCount(day.length);
        setWeekCount(week.length);
      })();
      return () => {
        alive = false;
      };
    }, [])
  );

  return (
    <Screen>
      <Title>复习</Title>
      <Subtitle>按天巩固薄弱点，按周回顾本周错题。</Subtitle>

      <Card style={styles.card}>
        <Text style={styles.cardTitle}>今日复习</Text>
        <Text style={styles.cardBody}>到期应复习 + 今日新录入，共 {dayCount} 道</Text>
        <Button
          label={dayCount ? '开始今日复习' : '今天没有待复习'}
          onPress={() => router.push({ pathname: '/review/session', params: { mode: 'day' } })}
          disabled={!dayCount}
        />
      </Card>

      <Card style={styles.card}>
        <Text style={styles.cardTitle}>本周复习</Text>
        <Text style={styles.cardBody}>本周录入或尚未完全掌握，共 {weekCount} 道</Text>
        <Button
          label={weekCount ? '开始周复习场' : '本周暂无可练'}
          variant="secondary"
          onPress={() => router.push({ pathname: '/review/session', params: { mode: 'week' } })}
          disabled={!weekCount}
        />
      </Card>

      <View style={styles.hint}>
        <Text style={styles.hintText}>复习时点「忘了 / 模糊 / 记得」会自动安排下次复习日（1 / 3 / 7 天，可在设置调整）。</Text>
      </View>
    </Screen>
  );
}

const styles = StyleSheet.create({
  card: {
    marginTop: 18,
    gap: 12,
  },
  cardTitle: {
    fontSize: 20,
    fontWeight: '700',
    color: colors.ink,
  },
  cardBody: {
    fontSize: 15,
    color: colors.inkMuted,
    lineHeight: 22,
  },
  hint: {
    marginTop: 20,
  },
  hintText: {
    fontSize: 14,
    color: colors.inkSoft,
    lineHeight: 20,
  },
});
