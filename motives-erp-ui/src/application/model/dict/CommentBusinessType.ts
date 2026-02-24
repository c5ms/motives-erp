const CommentBusinessType = {
  BULK_ORDER: { name: "BULK_ORDER", label: "大货订单" },
  DELIVERY: { name: "DELIVERY", label: "出运" },
  PURCHASE: { name: "PURCHASE", label: "采购" },
  PRODUCE: { name: "PRODUCE", label: "加工" },
} as const;

export default CommentBusinessType;
export type CommentBusinessTypeValue = keyof typeof CommentBusinessType;
