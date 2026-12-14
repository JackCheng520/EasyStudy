import * as SecureStore from 'expo-secure-store';
import { eq } from 'drizzle-orm';

import type { AppSettings } from '@/src/types';

import { db } from '../client';
import { appSettings } from '../schema';

const API_KEY_SECURE = 'easy_study_api_key';

export const DEFAULT_SETTINGS: AppSettings = {
  apiBase: 'https://api.openai.com/v1',
  visionModel: 'gpt-4o',
  textModel: 'gpt-4o-mini',
  childName: '同学',
  autoVision: true,
  intervalAgainDays: 1,
  intervalHardDays: 3,
  intervalGoodDays: 7,
};

async function getRaw(key: string): Promise<string | null> {
  const rows = await db.select().from(appSettings).where(eq(appSettings.key, key)).limit(1);
  return rows[0]?.value ?? null;
}

async function setRaw(key: string, value: string): Promise<void> {
  const existing = await getRaw(key);
  if (existing === null) {
    await db.insert(appSettings).values({ key, value });
  } else {
    await db.update(appSettings).set({ value }).where(eq(appSettings.key, key));
  }
}

export async function getSettings(): Promise<AppSettings> {
  const [
    apiBase,
    visionModel,
    textModel,
    childName,
    autoVision,
    intervalAgainDays,
    intervalHardDays,
    intervalGoodDays,
  ] = await Promise.all([
    getRaw('apiBase'),
    getRaw('visionModel'),
    getRaw('textModel'),
    getRaw('childName'),
    getRaw('autoVision'),
    getRaw('intervalAgainDays'),
    getRaw('intervalHardDays'),
    getRaw('intervalGoodDays'),
  ]);

  return {
    apiBase: apiBase || DEFAULT_SETTINGS.apiBase,
    visionModel: visionModel || DEFAULT_SETTINGS.visionModel,
    textModel: textModel || DEFAULT_SETTINGS.textModel,
    childName: childName || DEFAULT_SETTINGS.childName,
    autoVision: autoVision === null ? DEFAULT_SETTINGS.autoVision : autoVision === '1',
    intervalAgainDays: Number(intervalAgainDays ?? DEFAULT_SETTINGS.intervalAgainDays),
    intervalHardDays: Number(intervalHardDays ?? DEFAULT_SETTINGS.intervalHardDays),
    intervalGoodDays: Number(intervalGoodDays ?? DEFAULT_SETTINGS.intervalGoodDays),
  };
}

export async function saveSettings(patch: Partial<AppSettings>): Promise<AppSettings> {
  const current = await getSettings();
  const next = { ...current, ...patch };
  await Promise.all([
    setRaw('apiBase', next.apiBase),
    setRaw('visionModel', next.visionModel),
    setRaw('textModel', next.textModel),
    setRaw('childName', next.childName),
    setRaw('autoVision', next.autoVision ? '1' : '0'),
    setRaw('intervalAgainDays', String(next.intervalAgainDays)),
    setRaw('intervalHardDays', String(next.intervalHardDays)),
    setRaw('intervalGoodDays', String(next.intervalGoodDays)),
  ]);
  return next;
}

export async function getApiKey(): Promise<string> {
  try {
    return (await SecureStore.getItemAsync(API_KEY_SECURE)) || '';
  } catch {
    return '';
  }
}

export async function setApiKey(key: string): Promise<void> {
  if (!key) {
    await SecureStore.deleteItemAsync(API_KEY_SECURE);
    return;
  }
  await SecureStore.setItemAsync(API_KEY_SECURE, key);
}
