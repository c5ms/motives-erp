import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialPurchaseOrderItemDto } from '@/application/model/dto/MaterialPurchaseOrderItemDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface MaterialPurchaseOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  category?: string;
  purpose?: string;
  status?: string;
  remark?: string;
  items?: Array<MaterialPurchaseOrderItemDto>;
}