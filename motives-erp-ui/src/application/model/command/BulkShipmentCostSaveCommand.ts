export interface BulkShipmentCostSaveCommand {
  id: number;
  commissionRate1?: number;
  commissionRate2?: number;
  customsDeclarationDate?: string;
  otherCost?: number;
  materialExportCostUsd?: number;
  otherFeeIds?: number[];
}
