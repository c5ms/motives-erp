/**
 * Meta 标签操作工具
 */

const APP_DEPT_CODE_META_NAME = 'app-dept-code';

/**
 * 获取 meta 标签内容
 */
export function getMetaContent(name: string): string | null {
  const meta = document.querySelector(`meta[name="${name}"]`) as HTMLMetaElement;
  return meta?.content || null;
}

/**
 * 设置 meta 标签内容
 */
export function setMetaContent(name: string, content: string): void {
  const meta = document.querySelector(`meta[name="${name}"]`) as HTMLMetaElement;
  if (meta) {
    meta.content = content;
  }
}

/**
 * 获取部门代码
 */
export function getDeptCode(): string | null {
  return getMetaContent(APP_DEPT_CODE_META_NAME);
}

/**
 * 设置部门代码
 */
export function setDeptCode(code: string): void {
  setMetaContent(APP_DEPT_CODE_META_NAME, code);
}

export default {
  getMetaContent,
  setMetaContent,
  getDeptCode,
  setDeptCode,
};