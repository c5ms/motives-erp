import type { FeeType } from '@/application/model/dto/ShipmentCostLedgerDto.ts';

export interface BulkShipmentCostDetailDto {
  id: number;
  bulkShipmentId: number;
  bulkOrderNo: string;
  invoiceNo: string;
  shipDate: string;
  shipQuantity: number;
  bookingId: number;
  bookingNo: string;
  deliveryBookingFeeId?: number;
  feeType?: FeeType;
  forwarderName?: string;
  payerId?: number;
  payerName?: string;
  currency: string;
  shippingCostOriginal: number;
  rate: number;
  shippingCostUsd: number;
}
