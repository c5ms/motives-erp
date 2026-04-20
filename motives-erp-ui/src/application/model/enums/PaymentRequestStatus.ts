const PaymentRequestStatus = {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  SUBMITTED: { name: 'SUBMITTED', label: '已提交', type: 'primary' },
  PAID: { name: 'PAID', label: '已付款', type: 'success' },
} as const;

export default PaymentRequestStatus;
