/**
 * Meta 标签操作工具
 */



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

