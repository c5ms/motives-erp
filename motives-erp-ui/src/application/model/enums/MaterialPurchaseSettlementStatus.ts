const MaterialPurchaseSettlementStatus = {
  DRAFT: { name: 'DRAFT', label: '草稿' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '已生效' },
  CANCELED: { name: 'CANCELED', label: '已撤销' },
} as const;

export default MaterialPurchaseSettlementStatus;