import type { BulkBudgetItemDto } from '@/application/model/dto/BulkBudgetItemDto.ts';
import type { BulkBudgetMaterialDto } from '@/application/model/dto/BulkBudgetMaterialDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface BulkBudgetDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  bulkOrderId?: number;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  status?: string;
  remark?: string;
  fabricFee?: number;
  accessoryFee?: number;
  exchangeRate?: number;
  taxRate?: number;
  materials?: Array<BulkBudgetMaterialDto>;
  items?: Array<BulkBudgetItemDto>;
}
