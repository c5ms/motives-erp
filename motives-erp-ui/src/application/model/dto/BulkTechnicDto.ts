import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';

export interface BulkTechnicDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleNo?: string;
  remark?: string;
  description?: string;
  fileIds?: Array<number>;
  status?: string;
}