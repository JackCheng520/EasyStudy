import dayjs from 'dayjs';

import { countQuestions, createQuestion } from './repos/questions';

export async function seedIfEmpty(): Promise<void> {
  const count = await countQuestions();
  if (count > 0) return;

  const now = dayjs();
  await createQuestion({
    subject: 'math',
    stem: '小明买了 3 本笔记本，每本 4.5 元，又买了 2 支笔，每支 2 元。他一共花了多少钱？',
    correctAnswer: '17.5 元',
    studentAnswer: '15 元',
    mistakeNote: '漏算了笔的价钱',
    knowledgeTags: ['小数乘法', '两步应用题'],
    source: 'manual',
    mastery: 0,
    nextReviewAt: now.toISOString(),
  });

  await createQuestion({
    subject: 'chinese',
    stem: '把下面的词语补充完整：聚精会（  ）',
    correctAnswer: '神',
    studentAnswer: '心',
    mistakeNote: '成语记忆混淆',
    knowledgeTags: ['成语'],
    source: 'manual',
    mastery: 1,
    nextReviewAt: now.add(1, 'day').toISOString(),
  });

  await createQuestion({
    subject: 'english',
    stem: 'Choose the correct word: There _____ many books on the shelf. (is / are)',
    correctAnswer: 'are',
    studentAnswer: 'is',
    mistakeNote: '主谓一致：复数名词用 are',
    knowledgeTags: ['there be', '主谓一致'],
    source: 'manual',
    mastery: 0,
    nextReviewAt: now.toISOString(),
  });
}
