import type { BulkBomGroupDto } from '@/application/model/dto/BulkBomGroupDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';

export interface BulkBomDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleNo?: string;
  status?: string;
  remark?: string;
  demandQty?: number;
  completedQty?: number;
  sizes?: Array<BulkBomSize>;
  colors?: Array<BulkBomColor>;
  pos?: Array<BulkBomPo>;
  groups?: Array<BulkBomGroupDto>;
}