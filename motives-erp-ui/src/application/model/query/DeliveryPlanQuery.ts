import DeliveryPlanStatus from "@/application/model/enums/DeliveryPlanStatus.ts";
import DeliveryPlanType from "@/application/model/enums/DeliveryPlanType.ts";

export default interface DeliveryPlanQuery {
  orderId?: number;
  customerId?: number;
  styleNo?: string;
  type?: keyof typeof DeliveryPlanType;
  status?: keyof typeof DeliveryPlanStatus;
}
