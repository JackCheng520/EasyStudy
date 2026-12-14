import { and, desc, eq, gte, isNull, lt, lte, or, sql } from 'drizzle-orm';

import type { Mastery, QuestionSource, Subject, WrongQuestion } from '@/src/types';

import { db } from '../client';
import { mapQuestion } from '../mappers';
import { wrongQuestions } from '../schema';

export type QuestionInput = {
  subject: Subject;
  stem: string;
  correctAnswer?: string | null;
  studentAnswer?: string | null;
  mistakeNote?: string | null;
  knowledgeTags?: string[];
  imageUri?: string | null;
  source: QuestionSource;
  mastery?: Mastery;
  nextReviewAt?: string;
};

export async function listQuestions(filters?: {
  subject?: Subject | 'all';
  mastery?: Mastery | 'all';
}): Promise<WrongQuestion[]> {
  const conditions = [isNull(wrongQuestions.deletedAt)];
  if (filters?.subject && filters.subject !== 'all') {
    conditions.push(eq(wrongQuestions.subject, filters.subject));
  }
  if (filters?.mastery !== undefined && filters.mastery !== 'all') {
    conditions.push(eq(wrongQuestions.mastery, filters.mastery));
  }
  const rows = await db
    .select()
    .from(wrongQuestions)
    .where(and(...conditions))
    .orderBy(desc(wrongQuestions.createdAt));
  return rows.map(mapQuestion);
}

export async function getQuestion(id: number): Promise<WrongQuestion | null> {
  const rows = await db
    .select()
    .from(wrongQuestions)
    .where(and(eq(wrongQuestions.id, id), isNull(wrongQuestions.deletedAt)))
    .limit(1);
  return rows[0] ? mapQuestion(rows[0]) : null;
}

export async function createQuestion(input: QuestionInput): Promise<WrongQuestion> {
  const now = new Date().toISOString();
  const nextReviewAt = input.nextReviewAt ?? now;
  const result = await db
    .insert(wrongQuestions)
    .values({
      subject: input.subject,
      stem: input.stem.trim(),
      correctAnswer: input.correctAnswer?.trim() || null,
      studentAnswer: input.studentAnswer?.trim() || null,
      mistakeNote: input.mistakeNote?.trim() || null,
      knowledgeTags: JSON.stringify(input.knowledgeTags ?? []),
      imageUri: input.imageUri ?? null,
      source: input.source,
      mastery: input.mastery ?? 0,
      nextReviewAt,
      createdAt: now,
      updatedAt: now,
      deletedAt: null,
    })
    .returning();
  return mapQuestion(result[0]);
}

export async function updateQuestion(
  id: number,
  patch: Partial<QuestionInput> & { mastery?: Mastery; nextReviewAt?: string }
): Promise<WrongQuestion | null> {
  const existing = await getQuestion(id);
  if (!existing) return null;
  const now = new Date().toISOString();
  const result = await db
    .update(wrongQuestions)
    .set({
      subject: patch.subject ?? existing.subject,
      stem: patch.stem?.trim() ?? existing.stem,
      correctAnswer:
        patch.correctAnswer !== undefined
          ? patch.correctAnswer?.trim() || null
          : existing.correctAnswer,
      studentAnswer:
        patch.studentAnswer !== undefined
          ? patch.studentAnswer?.trim() || null
          : existing.studentAnswer,
      mistakeNote:
        patch.mistakeNote !== undefined
          ? patch.mistakeNote?.trim() || null
          : existing.mistakeNote,
      knowledgeTags: JSON.stringify(patch.knowledgeTags ?? existing.knowledgeTags),
      imageUri: patch.imageUri !== undefined ? patch.imageUri : existing.imageUri,
      source: patch.source ?? existing.source,
      mastery: patch.mastery ?? existing.mastery,
      nextReviewAt: patch.nextReviewAt ?? existing.nextReviewAt,
      updatedAt: now,
    })
    .where(eq(wrongQuestions.id, id))
    .returning();
  return result[0] ? mapQuestion(result[0]) : null;
}

export async function softDeleteQuestion(id: number): Promise<void> {
  const now = new Date().toISOString();
  await db
    .update(wrongQuestions)
    .set({ deletedAt: now, updatedAt: now })
    .where(eq(wrongQuestions.id, id));
}

export async function countQuestions(): Promise<number> {
  const rows = await db
    .select({ count: sql<number>`count(*)` })
    .from(wrongQuestions)
    .where(isNull(wrongQuestions.deletedAt));
  return Number(rows[0]?.count ?? 0);
}

/** 今日复习：已到期 + 今日新建 */
export async function listDayReviewQueue(now = new Date()): Promise<WrongQuestion[]> {
  const endOfToday = new Date(now);
  endOfToday.setHours(23, 59, 59, 999);
  const startOfToday = new Date(now);
  startOfToday.setHours(0, 0, 0, 0);

  const rows = await db
    .select()
    .from(wrongQuestions)
    .where(
      and(
        isNull(wrongQuestions.deletedAt),
        or(
          lte(wrongQuestions.nextReviewAt, endOfToday.toISOString()),
          and(
            gte(wrongQuestions.createdAt, startOfToday.toISOString()),
            lte(wrongQuestions.createdAt, endOfToday.toISOString())
          )
        )
      )
    )
    .orderBy(wrongQuestions.nextReviewAt);

  // de-dupe by id while preserving order
  const seen = new Set<number>();
  return rows
    .map(mapQuestion)
    .filter((q) => {
      if (seen.has(q.id)) return false;
      seen.add(q.id);
      return true;
    });
}

/** 本周复习：本周录入或未完全掌握 */
export async function listWeekReviewQueue(now = new Date()): Promise<WrongQuestion[]> {
  const day = now.getDay() || 7; // Mon=1 ... Sun=7 with ||7 for Sunday when getDay=0 — adjust:
  // Use Monday as week start
  const monday = new Date(now);
  const dow = monday.getDay();
  const diff = dow === 0 ? -6 : 1 - dow;
  monday.setDate(monday.getDate() + diff);
  monday.setHours(0, 0, 0, 0);

  const rows = await db
    .select()
    .from(wrongQuestions)
    .where(
      and(
        isNull(wrongQuestions.deletedAt),
        or(gte(wrongQuestions.createdAt, monday.toISOString()), lt(wrongQuestions.mastery, 2))
      )
    )
    .orderBy(wrongQuestions.mastery, wrongQuestions.nextReviewAt);

  const seen = new Set<number>();
  return rows
    .map(mapQuestion)
    .filter((q) => {
      if (seen.has(q.id)) return false;
      seen.add(q.id);
      return true;
    });
}
