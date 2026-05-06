import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';

export interface LogisticsBillRequestDeptDto {
  id?: number;
  logisticsBillRequestId?: number;
  logisticsBillRequestNo?: string;
  deptId?: number;
  deptName?: string;
  companyId?: number;
  company?: Partial<CompanyDto>;
  amount?: number;
  isPaid?: boolean;
  paymentRequestId?: number;
}
