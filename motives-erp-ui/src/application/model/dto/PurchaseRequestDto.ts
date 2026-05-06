import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { PurchaseRequestItemDto } from '@/application/model/dto/PurchaseRequestItemDto.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface PurchaseRequestDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  category?: string;
  status?: string;
  remark?: string;
  planFactoryId?: number;
  planFactory?: Partial<FactoryDto>;
  planEmlHeadId?: number;
  planEmlHead?: Partial<SasNptsEmlHeadDto>;
  items?: Array<PurchaseRequestItemDto>;
  totalQuantity?: number;
}
