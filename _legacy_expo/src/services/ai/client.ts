import * as FileSystem from 'expo-file-system/legacy';

import type { GradeResult, SimilarQuestion, VisionExtractResult, WrongQuestion } from '@/src/types';
import { getApiKey, getSettings } from '@/src/db/repos/settings';

import {
  GRADE_SYSTEM,
  VISION_SYSTEM,
  gradeUserPrompt,
  similarSystemPrompt,
  similarUserPrompt,
} from './prompts';
import { parseGradeResult, parseSimilarQuestions, parseVisionResult, ruleGrade } from './parsers';

type ChatMessage =
  | { role: 'system' | 'user' | 'assistant'; content: string }
  | {
      role: 'user';
      content: Array<
        | { type: 'text'; text: string }
        | { type: 'image_url'; image_url: { url: string } }
      >;
    };

export class AiError extends Error {
  constructor(message: string) {
    super(message);
    this.name = 'AiError';
  }
}

async function chatCompletion(params: {
  model: string;
  messages: ChatMessage[];
  temperature?: number;
}): Promise<string> {
  const settings = await getSettings();
  const apiKey = await getApiKey();
  if (!apiKey) {
    throw new AiError('请先在设置里填写 API Key');
  }

  const base = settings.apiBase.replace(/\/$/, '');
  const url = `${base}/chat/completions`;

  const doRequest = async () => {
    const res = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${apiKey}`,
      },
      body: JSON.stringify({
        model: params.model,
        messages: params.messages,
        temperature: params.temperature ?? 0.3,
      }),
    });
    if (!res.ok) {
      const text = await res.text();
      throw new AiError(`AI 请求失败 (${res.status}): ${text.slice(0, 200)}`);
    }
    const json = (await res.json()) as {
      choices?: Array<{ message?: { content?: string } }>;
    };
    const content = json.choices?.[0]?.message?.content;
    if (!content) throw new AiError('AI 返回为空');
    return content;
  };

  try {
    return await doRequest();
  } catch (err) {
    // one retry
    try {
      return await doRequest();
    } catch {
      throw err;
    }
  }
}

async function imageToDataUrl(uri: string): Promise<string> {
  const base64 = await FileSystem.readAsStringAsync(uri, {
    encoding: FileSystem.EncodingType.Base64,
  });
  const lower = uri.toLowerCase();
  const mime = lower.endsWith('.png')
    ? 'image/png'
    : lower.endsWith('.webp')
      ? 'image/webp'
      : 'image/jpeg';
  return `data:${mime};base64,${base64}`;
}

export async function extractQuestionFromImage(imageUri: string): Promise<VisionExtractResult> {
  const settings = await getSettings();
  const dataUrl = await imageToDataUrl(imageUri);
  const content = await chatCompletion({
    model: settings.visionModel,
    messages: [
      { role: 'system', content: VISION_SYSTEM },
      {
        role: 'user',
        content: [
          { type: 'text', text: '请识别这道五年级错题。' },
          { type: 'image_url', image_url: { url: dataUrl } },
        ],
      },
    ],
    temperature: 0.1,
  });
  return parseVisionResult(content);
}

export async function generateSimilarQuestions(question: WrongQuestion): Promise<SimilarQuestion[]> {
  const settings = await getSettings();
  const content = await chatCompletion({
    model: settings.textModel,
    messages: [
      { role: 'system', content: similarSystemPrompt(question) },
      { role: 'user', content: similarUserPrompt(question) },
    ],
    temperature: 0.6,
  });
  return parseSimilarQuestions(content);
}

export async function gradeAnswer(params: {
  stem: string;
  correctAnswer: string;
  userAnswer: string;
}): Promise<GradeResult> {
  const ruled = ruleGrade(params.userAnswer, params.correctAnswer);
  if (ruled) return ruled;

  const settings = await getSettings();
  try {
    const content = await chatCompletion({
      model: settings.textModel,
      messages: [
        { role: 'system', content: GRADE_SYSTEM },
        {
          role: 'user',
          content: gradeUserPrompt(params.stem, params.correctAnswer, params.userAnswer),
        },
      ],
      temperature: 0,
    });
    return parseGradeResult(content);
  } catch {
    return {
      isCorrect: false,
      feedback: `暂时无法智能批改。参考答案：${params.correctAnswer}`,
    };
  }
}
