import type CustomerVo from "../vo/CustomerVo";
import type BulkMaterialDto from "./BulkMaterialDto.ts";
import type BulkPlanSkuDto from "@/application/model/dto/BulkPlanSkuDto.ts";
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
  budgetStatus?: string;
  materialPlanStatus?: string;
  productionStatus?: string;
  remark?: string;
  configByOrder?: boolean;
  configByColor?: boolean;
  configBySize?: boolean;
  isConsumptionSeparated?: boolean;
  sizes: BulkPlanSizeDto[];
  colors: BulkPlanColorDto[];
  customerOrderNos: BulkPlanCustomerOrderNoDto[];
  skus: BulkPlanSkuDto[];
  materialDemandCount?: number;
  materialCompletedCount?: number;
  materials?: BulkMaterialDto[];
  createAt?: string;
  updateAt?: string;
}

