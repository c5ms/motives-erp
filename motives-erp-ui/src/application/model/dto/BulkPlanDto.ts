import type CustomerVo from "../vo/CustomerVo";
import type BulkMaterialDto from "./BulkMaterialDto.ts";

export default interface BulkPlanDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  name?: string;
  status?: string;
  budgetStatus?: string;
  materialPlanStatus?: string;
  productionStatus?: string;
  remark?: string;
  sizes?: string[];
  colors?: string[];
  customerOrderNos?: string[];
  materialDemandCount?: number;
  materialCompletedCount?: number;
  fabrics?: BulkMaterialDto[];
  accessories?: BulkMaterialDto[];
  createAt?: string;
  updateAt?: string;
}
