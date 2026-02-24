const CommentLevel = {
  COMMENT: { name: "COMMENT", label: "评论" },
  REPLY: { name: "REPLY", label: "回复" },
} as const;

export default CommentLevel;
export type CommentLevelValue = keyof typeof CommentLevel;
