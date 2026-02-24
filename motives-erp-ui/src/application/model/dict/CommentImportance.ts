const CommentImportance = {
  NORMAL: { name: "NORMAL", label: "普通", type: "info" as const },
  IMPORTANT: { name: "IMPORTANT", label: "重要", type: "warning" as const },
} as const;

export default CommentImportance;
export type CommentImportanceValue = keyof typeof CommentImportance;
