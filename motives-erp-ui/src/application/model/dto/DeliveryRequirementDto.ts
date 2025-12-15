import type SalesOrderItemVo from "@/application/model/vo/SalesOrderItemVo.ts";
import type DeliveryRequirementType from "@/application/model/enums/DeliveryRequirementType.ts";

export default interface DeliveryRequirementDto {
  id?: number;
  planId?: number;
  type?: keyof typeof DeliveryRequirementType;
  quantity?: number;
  orderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  deliveryPending?: number;
  deliveryActual?: number;
}
