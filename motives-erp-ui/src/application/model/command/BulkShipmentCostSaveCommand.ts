export interface BulkShipmentCostSaveCommand {
  id: number
  commissionCost?: number
  taxCostUsd?: number
  customsDeclarationDate?: string
  otherCost?: number
}