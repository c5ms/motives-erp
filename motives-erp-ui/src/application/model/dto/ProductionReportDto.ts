import type ProductionPlanVo from "@/application/model/vo/ProductionPlanVo.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import type ProductionReportItemDto from "@/application/model/dto/ProductionReportItemDto.ts";

export default interface ProductionReportDto {
  id?: number;
  reportDate?: string;
  planId?: number;
  plan?: ProductionPlanVo;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  contractId?: number;
  customerId?: number;
  customer?: CustomerVo;
  factoryId?: number;
  factory?: FactoryVo;
  styleNo?: string;
  remark?: string;
  quantity?: number;
  defectiveQuantity?: number;
  items?: ProductionReportItemDto[];
}