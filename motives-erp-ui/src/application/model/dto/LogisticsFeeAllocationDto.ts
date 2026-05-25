export interface LogisticsFeeAllocationDto {
  id?: number;
  logisticsAcceptanceId?: number;
  logisticsFeeId?: number;
  feeType?: string;
  bulkShipmentId?: number;
  materialShipmentId?: number;
  invoiceNo?: string;
  currency?: string;
  allocatedAmount?: number;
  forwarderName?: string;
}
