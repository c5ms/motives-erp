export interface BulkMaterialCostFreightDto {
  id?: number;
  materialCostId?: number;
  materialShipmentId?: number;
  materialShipmentNo?: string;
  logisticsFeeId?: number;
  feeType?: string;
  currency?: string;
  allocatedAmountOriginal?: number;
  allocatedAmountUsd?: number;
  payerId?: number;
  payerName?: string;
  logisticsAcceptanceNo?: string;
  materialReceiptNo?: string;
}
