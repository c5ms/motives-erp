import FeeType from '@/application/model/enums/FeeType.ts';

export interface LogisticsFeeAllocationDto {
  id: number;
  logisticsAcceptanceId: number;
  logisticsFeeId: number;
  feeType: typeof FeeType;
  bulkShipmentId: number;
  materialShipmentId: number;
  invoiceNo: string;
  currency: string;
  allocatedAmount: number;
  forwarderName: string;
  payerName: string;
}