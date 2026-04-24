import type { CustomerDto } from './CustomerDto';
import type { DingDeptDto } from './DingDeptDto';

export interface ProfitRateDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  departmentId?: number;
  department?: Partial<DingDeptDto>;
  bizType?: string;
  costRate?: number;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
}