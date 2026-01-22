import type CustomerVo from "../vo/CustomerVo";
import type BulkBomDto from "./BulkBomDto.ts";
import type BulkPlanSizeDto from "@/application/model/dto/BulkPlanSizeDto.ts";
import type BulkPlanColorDto from "@/application/model/dto/BulkPlanColorDto.ts";
import type BulkPlanCustomerOrderNoDto from "@/application/model/dto/BulkPlanCustomerOrderNoDto.ts";

export default interface BulkPlanDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  name?: string;
  status?: string;
  materialPlanStatus?: string;
  productionStatus?: string;
  remark?: string;
  sizes: BulkPlanSizeDto[];
  colors: BulkPlanColorDto[];
  customerOrderNos: BulkPlanCustomerOrderNoDto[];
  boms?: BulkBomDto[];
  createAt?: string;
  updateAt?: string;
}

