const CommentImportance = {
  NORMAL: { name: 'NORMAL', label: '普通', type: 'warning' as const },
  IMPORTANT: { name: 'IMPORTANT', label: '重要', type: 'primary' as const },
} as const;

export default CommentImportance;
export type CommentImportanceValue = keyof typeof CommentImportance;
