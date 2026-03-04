import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { DeliveryBookingFeeDto } from '@/application/model/dto/DeliveryBookingFeeDto.ts';

export interface DeliveryBookingDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  goodType?: string;
  feeAllocationMethod?: string;
  remark?: string;
  totalPlanQuantity?: number;
  totalStockedQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalContainerQuantity?: number;
  totalVolume?: number;
  totalValue?: number;
  invoiceNos?: Array<string>;
  status?: string;
  bookedAt?: string;
  bookingNo?: string;
  bookingRemark?: string;
  cargoReadyAt?: string;
  cargoReadyRemark?: string;
  shippedAt?: string;
  shippedRemark?: string;
  deliveredAt?: string;
  deliveredRemark?: string;
  fees?: Array<DeliveryBookingFeeDto>;
}