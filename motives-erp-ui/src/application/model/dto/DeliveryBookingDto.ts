import type { CustomerVo } from "@/application/model/vo/CustomerVo"
import type { ForwarderVo } from "@/application/model/vo/ForwarderVo"
import type { DeliveryBookingFeeDto } from "@/application/model/dto/DeliveryBookingFeeDto.ts";

export interface DeliveryBookingDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  goodType?: string;
  feeAllocationMethod?: string;
  forwarderId?: number | null;
  forwarderVo?: ForwarderVo | null;
  remark?: string;
  totalQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalContainerQuantity?: number;
  totalVolume?: number;
  totalValue?: number;
  invoiceNos?: string[];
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
  fees?: DeliveryBookingFeeDto[];
  createAt?: string;
  updateAt?: string;
}
