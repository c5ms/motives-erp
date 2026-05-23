export interface BulkMaterialCostFreightDto {
  id?: number;
  materialCostId?: number;
  materialExportId?: number;
  materialExportNo?: string;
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
