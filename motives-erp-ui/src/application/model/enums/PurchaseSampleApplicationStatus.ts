const PurchaseSampleApplicationStatus = {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  SUBMITTED: { name: 'SUBMITTED', label: '已提交', type: 'warning' },
  PURCHASE_CONFIRMED: { name: 'PURCHASE_CONFIRMED', label: '采购确认', type: 'primary' },
  APPROVED: { name: 'APPROVED', label: '审批完成', type: 'success' },
  REJECTED: { name: 'REJECTED', label: '已拒绝', type: 'danger' },
  REVOKED: { name: 'REVOKED', label: '已撤回', type: 'info' },
  PAID: { name: 'PAID', label: '已付款', type: 'success' },
} as const;

export default PurchaseSampleApplicationStatus;