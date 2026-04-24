import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface BulkTechnicDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  remark?: string;
  description?: string;
  fileIds?: Array<number>;
  status?: string;
}
