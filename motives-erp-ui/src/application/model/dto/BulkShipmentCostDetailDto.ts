export interface BulkShipmentCostDetailDto {
  id: number
  bulkShipmentId: number
  invoiceNo: string
  shipDate: string
  shipQuantity: number
  bookingId: number
  bookingNo: string
  currency: string
  shippingCostOriginal: number
  rate: number
  shippingCostUsd: number
}