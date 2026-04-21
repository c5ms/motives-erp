import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';

export interface DeliveryBookingFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryBookingId?: number;
  forwarderId?: number;
  forwarderVo?: Partial<ForwarderDto>;
  feeType?: string;
  currency?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
}
