import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';
import type { ShareLogisticsBillDto } from '@/application/model/dto/ShareLogisticsBillDto.ts';

export interface ShareBillRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  feeType?: string;
  totalAmount?: number;
  companyId?: number;
  companyVo?: CompanyDto;
  forwarderId?: number;
  forwarderVo?: ForwarderDto;
  payeeType?: string;
  advancePayment?: boolean;
  remark?: string;
  status?: string;
  logisticsBills?: Array<ShareLogisticsBillDto>;
}