const PurchaseSettlementStatus = {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '已生效', type: 'success' },
  CANCELED: { name: 'CANCELED', label: '已撤销', type: 'danger' },
} as const;

export default PurchaseSettlementStatus;
