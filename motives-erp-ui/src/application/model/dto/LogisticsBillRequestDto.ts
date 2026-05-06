import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';
import type { LogisticsBillRequestDeptDto } from '@/application/model/dto/LogisticsBillRequestDeptDto.ts';
import type { LogisticsBillRequestEntryDto } from '@/application/model/dto/LogisticsBillRequestEntryDto.ts';
import type { LogisticsBillRequestItemDto } from '@/application/model/dto/LogisticsBillRequestItemDto.ts';

export interface LogisticsBillRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  feeType?: string;
  totalAmount?: number;
  forwarderId?: number;
  forwarderVo?: Partial<ForwarderDto>;
  payeeType?: string;
  advancePayment?: boolean;
  remark?: string;
  currency?: string;
  status?: string;
  logisticsBillRequestItems?: Array<LogisticsBillRequestItemDto>;
  entries?: Array<LogisticsBillRequestEntryDto>;
  depts?: Array<LogisticsBillRequestDeptDto>;
  paymentStatus?: string;
}
