import type CustomerVo from "../vo/CustomerVo";
import type BulkOrderDto from "./BulkOrderDto.ts";
import type BulkBudgetMaterialDto from "./BulkBudgetMaterialDto.ts";

export default interface BulkBudgetDto {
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
  detailMode?: boolean;
  materials?: BulkBudgetMaterialDto[];
  orders?: BulkOrderDto[];
  createAt?: string;
  updateAt?: string;
}

