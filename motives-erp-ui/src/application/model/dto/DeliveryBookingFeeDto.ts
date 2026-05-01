import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { FeeType } from '@/application/model/dto/ShipmentCostLedgerDto.ts';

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
  feeType?: FeeType;
  currency?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
}
