import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface DingApprovalDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  processInstanceId?: string;
  businessId?: string;
  title?: string;
  status?: string;
  originatorUserId?: string;
  originatorUserName?: string;
  originatorDeptName?: string;
  result?: string;
  bizAction?: string;
  fieldMap?: Record<string, any><String, String>;
  finishTime?: string;
  contractNo?: string;
  supplier?: Partial<SupplierDto>;
  customer?: Partial<CustomerDto>;
  taxAmount?: number;
  totalAmountWithTax?: number;
  currency?: string;
  waitExecutorUserIds?: Array<string>;
  waitExecutorUserNames?: Array<string>;
}