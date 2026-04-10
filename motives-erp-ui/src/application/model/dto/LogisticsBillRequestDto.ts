import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';
import type { LogisticsBillRequestItemDto } from '@/application/model/dto/LogisticsBillRequestItemDto.ts';
import type { LogisticsBillRequestDeptDto } from '@/application/model/dto/LogisticsBillRequestDeptDto.ts';

export interface LogisticsBillRequestEntryDto {
  deptId?: number;
  deptName?: string;
  customerId?: number;
  customerShortName?: string;
  type?: string;
  amount?: number;
  ticketCount?: number;
}

export interface LogisticsBillRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  feeType?: string;
  totalAmount?: number;
  forwarderId?: number;
  forwarderVo?: ForwarderDto;
  payeeType?: string;
  advancePayment?: boolean;
  remark?: string;
  currency?: string;
  status?: string;
  paymentStatus?: string; // UNPAID | PARTIAL_PAID | PAID
  logisticsBillRequestItems?: Array<LogisticsBillRequestItemDto>;
  entries?: Array<LogisticsBillRequestEntryDto>;
  depts?: Array<LogisticsBillRequestDeptDto>;
}
