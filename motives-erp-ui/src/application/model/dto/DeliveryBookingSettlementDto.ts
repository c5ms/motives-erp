import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto.ts';
import type { DeliveryBookingSettlementFeeDto } from '@/application/model/dto/DeliveryBookingSettlementFeeDto.ts';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';

export interface DeliveryBookingSettlementDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  deliveryBookingId?: number;
  deliveryBooking?: Partial<DeliveryBookingDto>;
  payerId?: number;
  payer?: Partial<CompanyDto>;
  payeeId?: number;
  payee?: Partial<ForwarderDto>;
  currency?: string;
  status?: string;
  totalAmount?: number;
  settlementFees?: Array<DeliveryBookingSettlementFeeDto>;
  remark?: string;
  invoiceRemark?: string;
  settlementDate?: string;
  settler?: string;
  paymentRequestId?: number;
  isPaid?: boolean;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    revoke?: boolean;
    createPaymentRequest?: boolean;
  };
}
