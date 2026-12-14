import { drizzle } from 'drizzle-orm/expo-sqlite';
import { openDatabaseSync } from 'expo-sqlite';

import * as schema from './schema';

const expoDb = openDatabaseSync('easy-study.db');

export const db = drizzle(expoDb, { schema });

export function runMigrations() {
  expoDb.execSync(`
    PRAGMA journal_mode = WAL;

    CREATE TABLE IF NOT EXISTS wrong_questions (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      subject TEXT NOT NULL,
      stem TEXT NOT NULL,
      correct_answer TEXT,
      student_answer TEXT,
      mistake_note TEXT,
      knowledge_tags TEXT NOT NULL DEFAULT '[]',
      image_uri TEXT,
      source TEXT NOT NULL DEFAULT 'manual',
      mastery INTEGER NOT NULL DEFAULT 0,
      next_review_at TEXT NOT NULL,
      created_at TEXT NOT NULL,
      updated_at TEXT NOT NULL,
      deleted_at TEXT
    );

    CREATE TABLE IF NOT EXISTS review_logs (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      question_id INTEGER NOT NULL,
      reviewed_at TEXT NOT NULL,
      result TEXT NOT NULL,
      mode TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS practice_sets (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      source_question_id INTEGER NOT NULL,
      created_at TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS practice_items (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      set_id INTEGER NOT NULL,
      stem TEXT NOT NULL,
      answer TEXT NOT NULL,
      explanation TEXT,
      user_answer TEXT,
      is_correct INTEGER,
      created_at TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS app_settings (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      key TEXT NOT NULL UNIQUE,
      value TEXT NOT NULL
    );
  `);
}
