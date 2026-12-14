import { runMigrations } from './client';
import { seedIfEmpty } from './seed';

let ready: Promise<void> | null = null;

export function initDatabase(): Promise<void> {
  if (!ready) {
    ready = (async () => {
      runMigrations();
      await seedIfEmpty();
    })();
  }
  return ready;
}

export { db } from './client';
