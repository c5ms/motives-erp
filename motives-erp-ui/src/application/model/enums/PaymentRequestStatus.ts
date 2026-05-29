const PaymentRequestStatus = {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  REVIEW: { name: 'REVIEW', label: '审批中', type: 'info' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '已生效', type: 'success' },
  PAID: { name: 'PAID', label: '已付款', type: 'success' },
  REFUSE: { name: 'REFUSE', label: '已拒绝', type: 'danger' },
  REVOKED: { name: 'REVOKED', label: '已撤销', type: 'danger' },
} as const;

export default PaymentRequestStatus;