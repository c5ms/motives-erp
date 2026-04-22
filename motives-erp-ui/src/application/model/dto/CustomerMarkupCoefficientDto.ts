import type { CustomerDto } from './CustomerDto';

export interface CustomerMarkupCoefficientDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  coefficient?: number;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
}