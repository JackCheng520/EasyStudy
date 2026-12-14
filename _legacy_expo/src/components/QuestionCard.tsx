import { Pressable, StyleSheet, Text, View } from 'react-native';
import dayjs from 'dayjs';

import type { WrongQuestion } from '@/src/types';
import { MASTERY_LABELS, SUBJECT_LABELS } from '@/src/types';
import { colors } from '@/src/theme/colors';

export function QuestionCard({
  item,
  onPress,
}: {
  item: WrongQuestion;
  onPress: () => void;
}) {
  const subjectColor = colors[item.subject];
  return (
    <Pressable onPress={onPress} style={({ pressed }) => [styles.card, pressed && { opacity: 0.9 }]}>
      <View style={styles.meta}>
        <View style={[styles.badge, { backgroundColor: subjectColor }]}>
          <Text style={styles.badgeText}>{SUBJECT_LABELS[item.subject]}</Text>
        </View>
        <Text style={styles.mastery}>{MASTERY_LABELS[item.mastery]}</Text>
      </View>
      <Text style={styles.stem} numberOfLines={3}>
        {item.stem}
      </Text>
      <Text style={styles.date}>{dayjs(item.createdAt).format('MM-DD HH:mm')}</Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    backgroundColor: colors.bgElevated,
    borderRadius: 16,
    padding: 14,
    borderWidth: 1,
    borderColor: colors.border,
    marginBottom: 10,
    gap: 8,
  },
  meta: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  badge: {
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  badgeText: {
    color: '#fff',
    fontWeight: '700',
    fontSize: 13,
  },
  mastery: {
    color: colors.inkMuted,
    fontSize: 13,
    fontWeight: '600',
  },
  stem: {
    fontSize: 17,
    lineHeight: 24,
    color: colors.ink,
  },
  date: {
    fontSize: 12,
    color: colors.inkSoft,
  },
});
