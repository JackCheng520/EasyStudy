import type { InferSelectModel } from 'drizzle-orm';

import type { Mastery, QuestionSource, Subject, WrongQuestion } from '@/src/types';

import { wrongQuestions } from './schema';

type Row = InferSelectModel<typeof wrongQuestions>;

export function mapQuestion(row: Row): WrongQuestion {
  let tags: string[] = [];
  try {
    tags = JSON.parse(row.knowledgeTags || '[]');
  } catch {
    tags = [];
  }
  return {
    id: row.id,
    subject: row.subject as Subject,
    stem: row.stem,
    correctAnswer: row.correctAnswer,
    studentAnswer: row.studentAnswer,
    mistakeNote: row.mistakeNote,
    knowledgeTags: Array.isArray(tags) ? tags : [],
    imageUri: row.imageUri,
    source: row.source as QuestionSource,
    mastery: row.mastery as Mastery,
    nextReviewAt: row.nextReviewAt,
    createdAt: row.createdAt,
    updatedAt: row.updatedAt,
    deletedAt: row.deletedAt,
  };
}
