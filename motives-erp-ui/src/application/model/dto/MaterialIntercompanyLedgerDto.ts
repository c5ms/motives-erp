import type { MaterialLedgerDirection } from '@/application/model/dto/MaterialInboundLedgerTransactionDto.ts'

export type MaterialIntercompanyBizType = 'SHIPMENT_IN' | 'INTERNAL_TRANSFER'

export interface MaterialIntercompanyLedgerTransactionDto {
  id?: number
  ledgerId?: number
  direction?: MaterialLedgerDirection
  bizType?: MaterialIntercompanyBizType
  qty?: number
  originalAmount?: number
  markupAmount?: number
  totalAmount?: number
  businessDate?: string
  transactionTime?: string
  targetCompanyId?: number
  deliveryRequestId?: number
  materialShipmentId?: number
}

export interface MaterialIntercompanyLedgerDto {
  id?: number
  materialId?: number
  supplierId?: number
  factoryId?: number
  customerId?: number
  styleId?: number
  bulkOrderId?: number
  contractId?: number
  sellerId?: number
  buyerId?: number
  receiptItemId?: number

  material?: { id?: number; supplierArticle?: string; invoiceName?: string }
  supplier?: { id?: number; shortName?: string }
  factory?: { id?: number; shortName?: string }
  customer?: { id?: number; shortName?: string }
  style?: { id?: number; styleNo?: string }
  bulkOrder?: { id?: number; no?: string; po?: string }
  contract?: { id?: number; no?: string }
  seller?: { id?: number; shortName?: string }
  buyer?: { id?: number; shortName?: string }

  transferDate?: string
  businessDate?: string
  currency?: string

  inQty?: number
  inOriginalAmount?: number
  inMarkupAmount?: number
  inTotalAmount?: number

  outQty?: number
  outOriginalAmount?: number
  outMarkupAmount?: number
  outTotalAmount?: number

  balanceQty?: number
  balanceOriginalAmount?: number
  balanceMarkupAmount?: number
  balanceTotalAmount?: number

  transactions?: MaterialIntercompanyLedgerTransactionDto[]
}