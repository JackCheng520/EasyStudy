import * as FileSystem from 'expo-file-system/legacy';

const DIR = `${FileSystem.documentDirectory}questions/`;

async function ensureDir() {
  const info = await FileSystem.getInfoAsync(DIR);
  if (!info.exists) {
    await FileSystem.makeDirectoryAsync(DIR, { intermediates: true });
  }
}

export async function persistQuestionImage(tempUri: string): Promise<string> {
  await ensureDir();
  const ext = tempUri.toLowerCase().includes('.png') ? 'png' : 'jpg';
  const dest = `${DIR}${Date.now()}-${Math.random().toString(36).slice(2, 8)}.${ext}`;
  await FileSystem.copyAsync({ from: tempUri, to: dest });
  return dest;
}
