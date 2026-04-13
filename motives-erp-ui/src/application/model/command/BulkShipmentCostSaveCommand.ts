export interface BulkShipmentCostSaveCommand {
  id: number
  customsCost?: number
  commissionCost?: number
  taxCostUsd?: number
  customsDeclarationDate?: string
  quotedGp?: number
  budgetGp?: number
  otherCost?: number
}