import type { CompanyDto } from './CompanyDto';

export interface LogisticsBillRequestDeptDto {
  id?: number;
  logisticsBillRequestId?: number;
  logisticsBillRequestNo?: string;
  deptId?: number;
  deptName?: string;
  companyId?: number;
  company?: CompanyDto;
  amount?: number;
  isPaid?: boolean;
  paymentRequestId?: number;
}
