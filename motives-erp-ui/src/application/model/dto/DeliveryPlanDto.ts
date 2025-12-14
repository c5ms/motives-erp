import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import type DeliveryPlanStatus from "@/application/model/enums/DeliveryPlanStatus.ts";
import type DeliveryPlanType from "@/application/model/enums/DeliveryPlanType.ts";
import type DeliveryRequirementDto from "@/application/model/dto/DeliveryRequirementDto.ts";

export default interface DeliveryPlanDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  orderId?: number;
  salesOrder?: SalesOrderVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  type?: keyof typeof DeliveryPlanType;
  status?: keyof typeof DeliveryPlanStatus;
  deliveryPending?: number;
  deliveryActual?: number;
  items?: DeliveryRequirementDto[];
}
