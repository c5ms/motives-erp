import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { DeptDto } from '@/application/model/dto/DeptDto.ts';

export interface ProfitRateDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  departmentId?: number;
  department?: Partial<DeptDto>;
  goodType?: string;
  profitRate?: number;
  costRate?: number;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
}
