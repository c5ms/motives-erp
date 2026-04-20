export interface BulkShipmentCostSaveCommand {
  id: number;
  commissionCost1?: number;
  commissionCost2?: number;
  taxCostUsd?: number;
  customsDeclarationDate?: string;
  otherCost?: number;
  fabricAccessoryExportFreightUsd?: number;
}
