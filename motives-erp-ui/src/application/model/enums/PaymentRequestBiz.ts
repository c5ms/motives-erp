const PaymentRequestBiz = {
  PURCHASE: { name: 'PURCHASE', label: '采购付款', type: 'success' },
  PRODUCTION: { name: 'PRODUCTION', label: '加工付款', type: 'success' },
  PURCHASE_ADVANCE: { name: 'PURCHASE_ADVANCE', label: '采购预付款', type: 'success' },
  PRODUCTION_ADVANCE: { name: 'PRODUCTION_ADVANCE', label: '加工预付款', type: 'success' },
  LOGISTICS: { name: 'LOGISTICS', label: '物流账单付款', type: 'success' },
  LOGISTICS_ACCEPTANCE_SETTLEMENT: { name: 'LOGISTICS_ACCEPTANCE_SETTLEMENT', label: '船务费结算付款', type: 'success' },
  OTHER_FEE: { name: 'OTHER_FEE', label: '费用登记付款', type: 'success' },
  SAMPLE_FEE: { name: 'SAMPLE_FEE', label: '调放样付款', type: 'success' },
  TARIFF_SETTLEMENT: { name: 'TARIFF_SETTLEMENT', label: '关税结算付款', type: 'success' },
} as const;

export default PaymentRequestBiz;
