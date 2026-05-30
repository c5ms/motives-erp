export interface BulkShipmentCostSaveCommand {
  id?: number;
  shippingCost?: number;
  commissionRate1?: number;
  commissionRate2?: number;
  customsAcceptanceDate?: string;
  otherCost?: number;
  materialShipmentCostUsd?: number;
  otherFeeIds?: Array<number>;
}
