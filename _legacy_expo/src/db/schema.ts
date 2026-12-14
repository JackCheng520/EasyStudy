import { integer, sqliteTable, text } from 'drizzle-orm/sqlite-core';

export const wrongQuestions = sqliteTable('wrong_questions', {
  id: integer('id').primaryKey({ autoIncrement: true }),
  subject: text('subject').notNull(), // chinese | math | english
  stem: text('stem').notNull(),
  correctAnswer: text('correct_answer'),
  studentAnswer: text('student_answer'),
  mistakeNote: text('mistake_note'),
  knowledgeTags: text('knowledge_tags').notNull().default('[]'),
  imageUri: text('image_uri'),
  source: text('source').notNull().default('manual'), // photo | manual
  mastery: integer('mastery').notNull().default(0), // 0 | 1 | 2
  nextReviewAt: text('next_review_at').notNull(),
  createdAt: text('created_at').notNull(),
  updatedAt: text('updated_at').notNull(),
  deletedAt: text('deleted_at'),
});

export const reviewLogs = sqliteTable('review_logs', {
  id: integer('id').primaryKey({ autoIncrement: true }),
  questionId: integer('question_id').notNull(),
  reviewedAt: text('reviewed_at').notNull(),
  result: text('result').notNull(), // again | hard | good
  mode: text('mode').notNull(), // day | week
});

export const practiceSets = sqliteTable('practice_sets', {
  id: integer('id').primaryKey({ autoIncrement: true }),
  sourceQuestionId: integer('source_question_id').notNull(),
  createdAt: text('created_at').notNull(),
});

export const practiceItems = sqliteTable('practice_items', {
  id: integer('id').primaryKey({ autoIncrement: true }),
  setId: integer('set_id').notNull(),
  stem: text('stem').notNull(),
  answer: text('answer').notNull(),
  explanation: text('explanation'),
  userAnswer: text('user_answer'),
  isCorrect: integer('is_correct'), // 0 | 1 | null
  createdAt: text('created_at').notNull(),
});

export const appSettings = sqliteTable('app_settings', {
  id: integer('id').primaryKey({ autoIncrement: true }),
  key: text('key').notNull().unique(),
  value: text('value').notNull(),
});
