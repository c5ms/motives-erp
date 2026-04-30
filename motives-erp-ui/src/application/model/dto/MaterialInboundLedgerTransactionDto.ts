export type MaterialInboundBizType = 'SETTLEMENT' | 'BULK_SHIPMENT' | 'MATERIAL_SHIPMENT' | 'INTERNAL_TRANSFER'
export type MaterialLedgerDirection = 'IN' | 'OUT'

export interface MaterialInboundLedgerTransactionDto {
  id?: number
  ledgerId?: number
  bizType?: MaterialInboundBizType
  direction?: MaterialLedgerDirection
  changeQty?: number
  amount?: number
  businessDate?: string
  transactionTime?: string
  receiptItemId?: number
  shipmentMaterialCostId?: number
}
