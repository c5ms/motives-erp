import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialPurchaseOrderItemDto } from '@/application/model/dto/MaterialPurchaseOrderItemDto.ts';

export interface MaterialPurchaseOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleNo?: string;
  season?: string;
  category?: string;
  purpose?: string;
  status?: string;
  remark?: string;
  items?: Array<MaterialPurchaseOrderItemDto>;
}