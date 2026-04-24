import type { DeliveryBookingSettlementFeeDto } from './DeliveryBookingSettlementFeeDto';

export interface DeliveryBookingSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  deliveryBookingId?: number;
  deliveryBooking?: any;
  payerId?: number;
  payer?: any;
  payeeId?: number;
  payee?: any;
  currency?: string;
  status?: string;
  totalAmount?: number;
  settlementFees?: DeliveryBookingSettlementFeeDto[];
  remark?: string;
  invoiceRemark?: string;
  settlementDate?: string;
  settler?: string;
  paymentRequestId?: number;
  isPaid?: boolean;
  $action?: any;
}
