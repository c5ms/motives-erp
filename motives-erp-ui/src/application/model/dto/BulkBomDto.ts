import type CustomerVo from "../vo/CustomerVo";
import type BulkBomGroupDto from "./BulkBomGroupDto.ts";
import type BulkBomSizeDto from "@/application/model/dto/BulkBomSizeDto.ts";
import type BulkBomColorDto from "@/application/model/dto/BulkBomColorDto.ts";
import type BulkBomCustomerOrderNoDto from "@/application/model/dto/BulkBomCustomerOrderNoDto.ts";

export default interface BulkBomDto {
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
  sizes: BulkBomSizeDto[];
  colors: BulkBomColorDto[];
  customerOrderNos: BulkBomCustomerOrderNoDto[];
  groups?: BulkBomGroupDto[];
  createAt?: string;
  updateAt?: string;
}

