import type { CustomerVo } from "../vo/CustomerVo";
import type { BulkOrderDto } from "./BulkOrderDto.ts";
import type { BulkBudgetMaterialDto } from "./BulkBudgetMaterialDto.ts";
import type { BulkBudgetItemDto } from "./BulkBudgetItemDto.ts";

export interface BulkBudgetDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  status?: string;
  budgetStatus?: string;
  remark?: string;
  fabricFee?: number | null;
  accessoryFee?: number | null;
  exchangeRate?: number | null;
  taxRate?: number | null;
  materials?: BulkBudgetMaterialDto[];
  items?: BulkBudgetItemDto[];
  createAt?: string;
  updateAt?: string;
}

