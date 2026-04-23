const GarmentInvoiceCounterpartStatus = {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'warning' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '已生效', type: 'success' }
} as const;

export default GarmentInvoiceCounterpartStatus;