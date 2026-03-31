const PaymentRequestBiz = {
  PURCHASE: { name: 'PURCHASE', label: '采购付款', type: 'primary' },
  PRODUCTION: { name: 'PRODUCTION', label: '加工付款', type: 'primary' },
} as const;

export default PaymentRequestBiz;