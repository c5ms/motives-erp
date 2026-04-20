const MaterialPurchaseSettlementStatus = {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'primary' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '已生效', type: 'success' },
  CANCELED: { name: 'CANCELED', label: '已撤销', type: 'warning' },
} as const;

export default MaterialPurchaseSettlementStatus;
