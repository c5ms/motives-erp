import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface BulkQuotationDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  season?: string;
  productName?: string;
  attachment?: string;
  remark?: string;
  quotationRound?: number;
  status?: string;
  color?: string;
  qty?: number;
  unitCost?: number;
  unitPrice?: number;
  gp?: number;
  currency?: string;
  isReturn?: boolean;
  incoterms?: string;
  groupCode?: string;
  groupName?: string;
}