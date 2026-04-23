export interface BulkMaterialCostFreightDto {
  id?: number
  materialCostId?: number
  materialPurchaseShipmentId?: number
  materialPurchaseShipmentNo?: string
  deliveryBookingFeeId?: number
  feeType?: string
  feeTypeCate?: string
  currency?: string
  allocatedAmountOriginal?: number
  allocatedAmountUsd?: number
  payerId?: number
  payerName?: string
  deliveryBookingNo?: string
  receiptNo?: string
}