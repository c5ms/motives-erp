import type { CompanyDto } from '@/application/model/dto/CompanyDto';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto';

export interface TransportFeeDto {
  id?: number;
  version?: number;
  transportOrderId?: number;
  companyId?: number;
  companyVo?: Partial<CompanyDto>;
  forwarderId?: number;
  forwarderVo?: Partial<ForwarderDto>;
  feeType?: string;
  currency?: string;
  expectedAmount?: number;
  actualAmount?: number;
  remark?: string;
}

export function createEmptyTransportFeeDto(): TransportFeeDto {
  return {};
}