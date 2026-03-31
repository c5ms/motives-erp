const PaymentRequestBiz = {
  PURCHASE_SETTLEMENT: { name: 'PURCHASE_SETTLEMENT', label: '采购费结算付款', type: 'primary' },
  PRODUCTION_SETTLEMENT: { name: 'PRODUCTION_SETTLEMENT', label: '加工费结算付款', type: 'primary' },
} as const;

export default PaymentRequestBiz;