import type { GradeResult, SimilarQuestion, Subject, VisionExtractResult } from '@/src/types';

function extractJson(text: string): unknown {
  const trimmed = text.trim();
  const fence = trimmed.match(/```(?:json)?\s*([\s\S]*?)```/i);
  const raw = fence ? fence[1].trim() : trimmed;
  const startObj = raw.indexOf('{');
  const startArr = raw.indexOf('[');
  let start = -1;
  if (startObj >= 0 && (startArr < 0 || startObj < startArr)) start = startObj;
  else start = startArr;
  if (start < 0) throw new Error('模型未返回 JSON');
  const candidate = raw.slice(start);
  return JSON.parse(candidate);
}

function asSubject(value: unknown): Subject {
  if (value === 'chinese' || value === 'math' || value === 'english') return value;
  if (value === '语文') return 'chinese';
  if (value === '数学') return 'math';
  if (value === '英语') return 'english';
  return 'math';
}

export function parseVisionResult(text: string): VisionExtractResult {
  const data = extractJson(text) as Record<string, unknown>;
  const stem = String(data.stem ?? '').trim();
  if (!stem) throw new Error('未能识别出题干，请手动填写');
  const tags = Array.isArray(data.knowledge_tags)
    ? data.knowledge_tags.map(String)
    : Array.isArray(data.knowledgeTags)
      ? data.knowledgeTags.map(String)
      : [];
  return {
    subject: asSubject(data.subject),
    stem,
    correctAnswer: data.correct_answer
      ? String(data.correct_answer)
      : data.correctAnswer
        ? String(data.correctAnswer)
        : undefined,
    knowledgeTags: tags,
    questionType: data.question_type
      ? String(data.question_type)
      : data.questionType
        ? String(data.questionType)
        : undefined,
  };
}

export function parseSimilarQuestions(text: string): SimilarQuestion[] {
  const data = extractJson(text);
  const list = Array.isArray(data)
    ? data
    : Array.isArray((data as { questions?: unknown }).questions)
      ? ((data as { questions: unknown[] }).questions)
      : null;
  if (!list) throw new Error('相似题解析失败');
  const items = list
    .map((item) => {
      const row = item as Record<string, unknown>;
      return {
        stem: String(row.stem ?? '').trim(),
        answer: String(row.answer ?? row.correct_answer ?? '').trim(),
        explanation: String(row.explanation ?? row.analysis ?? '').trim(),
      };
    })
    .filter((q) => q.stem && q.answer);
  if (items.length === 0) throw new Error('未生成有效相似题');
  return items.slice(0, 3);
}

export function parseGradeResult(text: string): GradeResult {
  const data = extractJson(text) as Record<string, unknown>;
  const isCorrect = Boolean(data.is_correct ?? data.isCorrect);
  return {
    isCorrect,
    feedback: String(data.feedback ?? (isCorrect ? '回答正确' : '再想一想')).trim(),
  };
}

/** 简单规则批改：去空格/大小写后精确或包含匹配 */
export function ruleGrade(userAnswer: string, correctAnswer: string): GradeResult | null {
  const a = userAnswer.trim().toLowerCase().replace(/\s+/g, '');
  const b = correctAnswer.trim().toLowerCase().replace(/\s+/g, '');
  if (!a || !b) return null;
  if (a === b) return { isCorrect: true, feedback: '回答正确！' };
  // 纯数字或短答案才用规则判定错误，长解答交给 AI
  if (b.length <= 20 && !/[。！？\n]/.test(correctAnswer)) {
    return { isCorrect: false, feedback: `参考答案：${correctAnswer}` };
  }
  return null;
}
