import type { ReviewMode, ReviewResult } from '@/src/types';
import { nextReviewDate, resultToMastery } from '@/src/features/mastery';

import { db } from '../client';
import { reviewLogs } from '../schema';
import { getSettings } from './settings';
import { updateQuestion } from './questions';

export async function submitReview(params: {
  questionId: number;
  result: ReviewResult;
  mode: ReviewMode;
}): Promise<void> {
  const settings = await getSettings();
  const now = new Date().toISOString();
  const mastery = resultToMastery(params.result);
  const nextReviewAt = nextReviewDate(params.result, settings);

  await db.insert(reviewLogs).values({
    questionId: params.questionId,
    reviewedAt: now,
    result: params.result,
    mode: params.mode,
  });

  await updateQuestion(params.questionId, { mastery, nextReviewAt });
}
