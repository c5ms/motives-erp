const PaymentRequestBiz = {
  PURCHASE: { name: 'PURCHASE', label: '采购付款', type: 'primary' },
  PRODUCTION: { name: 'PRODUCTION', label: '加工付款', type: 'primary' },
  PURCHASE_ADVANCE: { name: 'PURCHASE_ADVANCE', label: '采购预付款', type: 'warning' },
  PRODUCTION_ADVANCE: { name: 'PRODUCTION_ADVANCE', label: '加工预付款', type: 'warning' },
  LOGISTICS: { name: 'LOGISTICS', label: '物流账单付款', type: 'success' },
  LOGISTICS_ACCEPTANCE_SETTLEMENT: { name: 'LOGISTICS_ACCEPTANCE_SETTLEMENT', label: '船务费结算付款', type: 'primary' },
  OTHER_FEE: { name: 'OTHER_FEE', label: '费用登记付款', type: 'info' },
} as const;

export default PaymentRequestBiz;
