import type { WrongQuestion } from '@/src/types';
import { SUBJECT_LABELS } from '@/src/types';

export const VISION_SYSTEM = `你是小学五年级语数英错题助手。根据题目图片提取结构化信息。
只输出 JSON，不要 markdown，字段如下：
{
  "subject": "chinese" | "math" | "english",
  "stem": "完整题干文本",
  "correct_answer": "能看出的正确答案，没有则空字符串",
  "knowledge_tags": ["知识点1","知识点2"],
  "question_type": "选择题|填空题|计算题|应用题|阅读|其他"
}
科目判断依据内容语言与题型。题干尽量完整忠实。`;

export function similarSystemPrompt(q: WrongQuestion): string {
  return `你是小学五年级${SUBJECT_LABELS[q.subject]}老师。根据错题出 3 道举一反三练习。
要求：
1. 同知识点、难度贴近五年级，不超纲
2. 题干清晰，带标准答案与一两句解析
3. 不要照抄原题，数字/材料要换新
只输出 JSON 数组：
[
  {"stem":"...","answer":"...","explanation":"..."},
  {"stem":"...","answer":"...","explanation":"..."},
  {"stem":"...","answer":"...","explanation":"..."}
]`;
}

export function similarUserPrompt(q: WrongQuestion): string {
  return JSON.stringify(
    {
      subject: q.subject,
      stem: q.stem,
      correct_answer: q.correctAnswer,
      mistake_note: q.mistakeNote,
      knowledge_tags: q.knowledgeTags,
    },
    null,
    2
  );
}

export const GRADE_SYSTEM = `你是小学五年级老师，批改学生答案。
只输出 JSON：{"is_correct": true|false, "feedback": "简短中文反馈，错了给提示不要直接骂人"}
判断宽松合理：意思对、数值对即可算对；明显错误才判错。`;

export function gradeUserPrompt(stem: string, correctAnswer: string, userAnswer: string): string {
  return JSON.stringify({ stem, correct_answer: correctAnswer, student_answer: userAnswer });
}
