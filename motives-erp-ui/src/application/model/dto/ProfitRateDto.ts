import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto.ts';

export interface ProfitRateDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  departmentId?: number;
  department?: Partial<DingDeptDto>;
  goodType?: string;
  profitRate?: number;
  costRate?: number;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
}
