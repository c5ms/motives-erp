export interface BulkShipmentCostSaveCommand {
  id: number
  processingCost?: number
  shippingCost?: number
  customsCost?: number
  commissionCost?: number
}