import { onMounted } from 'vue';

interface ActionData<T = any> {
  data: T;
  timestamp: number;
  expiresAt?: number;
}

const actionStorage = new Map<string, ActionData>();

const DEFAULT_EXPIRES_MS = 5 * 60 * 1000;

function cleanupExpiredActions() {
  const now = Date.now();
  for (const [key, action] of actionStorage.entries()) {
    if (action.expiresAt && action.expiresAt < now) {
      actionStorage.delete(key);
    }
  }
}

if (typeof window !== 'undefined') {
  setInterval(cleanupExpiredActions, 60000);
}

function putQuickActions<T = any>(key: string, data: T, options?: { expiresIn?: number }): void {
  if (!key) {
    console.warn('[QuickAction] putQuickActions: key 不能为空');
    return;
  }

  const now = Date.now();
  const expiresIn = options?.expiresIn ?? DEFAULT_EXPIRES_MS;
  const expiresAt = now + expiresIn;

  actionStorage.set(key, {
    data,
    timestamp: now,
    expiresAt,
  });
}

function onQuickAction<T = any>(key: string, callback: (data: T) => void | Promise<void>): void {
  if (!key) {
    console.warn('[QuickAction] onQuickAction: key 不能为空');
    return;
  }

  onMounted(() => {
    const action = actionStorage.get(key);
    if (!action) {
      return;
    }

    cleanupExpiredActions();

    if (action.expiresAt && action.expiresAt < Date.now()) {
      actionStorage.delete(key);
      return;
    }

    try {
      const result = callback(action.data as T);
      if (result instanceof Promise) {
        result.catch(error => {
          console.error(`[QuickAction] 回调执行失败: ${key}`, error);
        });
      }
    } catch (error) {
      console.error(`[QuickAction] 回调执行失败: ${key}`, error);
    } finally {
      actionStorage.delete(key);
    }
  });
}

function hasQuickAction(key: string): boolean {
  cleanupExpiredActions();
  return actionStorage.has(key);
}

function getQuickAction<T = any>(key: string): T | undefined {
  cleanupExpiredActions();
  const action = actionStorage.get(key);
  if (!action) {
    return undefined;
  }
  if (action.expiresAt && action.expiresAt < Date.now()) {
    actionStorage.delete(key);
    return undefined;
  }
  return action.data as T;
}

function clearQuickAction(key: string): void {
  actionStorage.delete(key);
}

function clearAllQuickActions(): void {
  actionStorage.clear();
}

export { putQuickActions, onQuickAction, hasQuickAction, getQuickAction, clearQuickAction, clearAllQuickActions };
