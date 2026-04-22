import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';

export interface DeliveryBookingFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryBookingId?: number;
  forwarderId?: number;
  forwarderVo?: Partial<ForwarderDto>;
  companyId?: number;
  companyVo?: Partial<CompanyDto>;
  feeType?: string;
  currency?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
}
