import { eq } from 'drizzle-orm';

import type { SimilarQuestion } from '@/src/types';
import { degradeMastery } from '@/src/features/mastery';

import { db } from '../client';
import { practiceItems, practiceSets } from '../schema';
import { getQuestion, updateQuestion } from './questions';
import { getSettings } from './settings';
import { nextReviewDate } from '@/src/features/mastery';

export async function createPracticeSet(
  sourceQuestionId: number,
  items: SimilarQuestion[]
): Promise<{ setId: number; itemIds: number[] }> {
  const now = new Date().toISOString();
  const setRows = await db
    .insert(practiceSets)
    .values({ sourceQuestionId, createdAt: now })
    .returning();
  const setId = setRows[0].id;
  const itemIds: number[] = [];
  for (const item of items) {
    const rows = await db
      .insert(practiceItems)
      .values({
        setId,
        stem: item.stem,
        answer: item.answer,
        explanation: item.explanation,
        userAnswer: null,
        isCorrect: null,
        createdAt: now,
      })
      .returning();
    itemIds.push(rows[0].id);
  }
  return { setId, itemIds };
}

export async function getPracticeSet(setId: number) {
  const sets = await db.select().from(practiceSets).where(eq(practiceSets.id, setId)).limit(1);
  if (!sets[0]) return null;
  const items = await db.select().from(practiceItems).where(eq(practiceItems.setId, setId));
  return { set: sets[0], items };
}

export async function savePracticeAnswer(params: {
  itemId: number;
  userAnswer: string;
  isCorrect: boolean;
}): Promise<void> {
  await db
    .update(practiceItems)
    .set({
      userAnswer: params.userAnswer,
      isCorrect: params.isCorrect ? 1 : 0,
    })
    .where(eq(practiceItems.id, params.itemId));
}

export async function applyPracticeOutcome(sourceQuestionId: number, allCorrect: boolean) {
  const question = await getQuestion(sourceQuestionId);
  if (!question) return;
  const settings = await getSettings();
  if (allCorrect) {
    await updateQuestion(sourceQuestionId, {
      mastery: Math.min(2, question.mastery + 1) as 0 | 1 | 2,
      nextReviewAt: nextReviewDate('good', settings),
    });
  } else {
    await updateQuestion(sourceQuestionId, {
      mastery: degradeMastery(question.mastery),
      nextReviewAt: nextReviewDate('again', settings),
    });
  }
}
