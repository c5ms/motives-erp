import MaterialPlanStatus from "@/application/model/enums/MaterialPlanStatus.ts";
import MaterialPlanType from "@/application/model/enums/MaterialPlanType.ts";

export default interface MaterialPlanQuery {
  customerId?: number;
  type?: keyof typeof MaterialPlanType;
  status?: keyof typeof MaterialPlanStatus;
  styleNo?: string;
  materialName?: string;
}
