import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";

export default interface MaterialDevApplyDto {
  id?: number;
  version?: number;
  no?: string;
  category?: string;
  customerId?: number;
  customer?: CustomerVo;
  description?: string;
  styleNo?: string;
  requiredDeliveryDate?: string;
  status?: string;
  remark?: string;
  completedMaterialId?: number;
  completedMaterial?: MaterialVo;
  createAt?: string;
  updateAt?: string;
}
