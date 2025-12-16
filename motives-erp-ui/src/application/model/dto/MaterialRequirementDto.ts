import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import type SalesOrderItemVo from "@/application/model/vo/SalesOrderItemVo.ts";
import type MaterialRequirementStatus from "@/application/model/enums/MaterialRequirementStatus.ts";

export default interface MaterialRequirementDto {
  id?: number;
  planId?: number;
  materialId?: number;
  material?: MaterialVo;
  materialColor?: string;
  materialSize?: string;
  materialLossRate?:number;
  materialConsumption?: number;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  status?: keyof typeof MaterialRequirementStatus;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
}

