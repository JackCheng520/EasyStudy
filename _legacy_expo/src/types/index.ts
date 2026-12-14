export type Subject = 'chinese' | 'math' | 'english';
export type QuestionSource = 'photo' | 'manual';
export type Mastery = 0 | 1 | 2; // 未掌握 | 半掌握 | 已掌握
export type ReviewResult = 'again' | 'hard' | 'good';
export type ReviewMode = 'day' | 'week';

export interface WrongQuestion {
  id: number;
  subject: Subject;
  stem: string;
  correctAnswer: string | null;
  studentAnswer: string | null;
  mistakeNote: string | null;
  knowledgeTags: string[];
  imageUri: string | null;
  source: QuestionSource;
  mastery: Mastery;
  nextReviewAt: string;
  createdAt: string;
  updatedAt: string;
  deletedAt: string | null;
}

export interface ReviewLog {
  id: number;
  questionId: number;
  reviewedAt: string;
  result: ReviewResult;
  mode: ReviewMode;
}

export interface PracticeSet {
  id: number;
  sourceQuestionId: number;
  createdAt: string;
}

export interface PracticeItem {
  id: number;
  setId: number;
  stem: string;
  answer: string;
  explanation: string | null;
  userAnswer: string | null;
  isCorrect: number | null;
  createdAt: string;
}

export interface AppSettings {
  apiBase: string;
  visionModel: string;
  textModel: string;
  childName: string;
  autoVision: boolean;
  intervalAgainDays: number;
  intervalHardDays: number;
  intervalGoodDays: number;
}

export interface VisionExtractResult {
  subject: Subject;
  stem: string;
  correctAnswer?: string;
  knowledgeTags: string[];
  questionType?: string;
}

export interface SimilarQuestion {
  stem: string;
  answer: string;
  explanation: string;
}

export interface GradeResult {
  isCorrect: boolean;
  feedback: string;
}

export const SUBJECT_LABELS: Record<Subject, string> = {
  chinese: '语文',
  math: '数学',
  english: '英语',
};

export const MASTERY_LABELS: Record<Mastery, string> = {
  0: '未掌握',
  1: '半掌握',
  2: '已掌握',
};
