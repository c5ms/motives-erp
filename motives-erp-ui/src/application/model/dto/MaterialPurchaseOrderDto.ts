import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialPurchaseOrderItemDto } from '@/application/model/dto/MaterialPurchaseOrderItemDto.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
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
  planFactoryId?: number;
  planFactory?: Partial<FactoryDto>;
  planEmlHeadId?: number;
  planEmlHead?: Partial<SasNptsEmlHeadDto>;
  items?: Array<MaterialPurchaseOrderItemDto>;
}