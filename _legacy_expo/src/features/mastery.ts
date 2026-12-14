import dayjs from 'dayjs';

import type { AppSettings, Mastery, ReviewResult } from '@/src/types';

export function resultToMastery(result: ReviewResult): Mastery {
  if (result === 'again') return 0;
  if (result === 'hard') return 1;
  return 2;
}

export function nextReviewDate(
  result: ReviewResult,
  settings: Pick<AppSettings, 'intervalAgainDays' | 'intervalHardDays' | 'intervalGoodDays'>,
  from: Date = new Date()
): string {
  const days =
    result === 'again'
      ? settings.intervalAgainDays
      : result === 'hard'
        ? settings.intervalHardDays
        : settings.intervalGoodDays;
  return dayjs(from).add(days, 'day').startOf('day').toISOString();
}

export function degradeMastery(current: Mastery): Mastery {
  if (current <= 0) return 0;
  return (current - 1) as Mastery;
}
