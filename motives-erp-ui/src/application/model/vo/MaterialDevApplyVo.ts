import type CustomerVo from "@/application/model/vo/CustomerVo.ts";

export default interface MaterialDevApplyVo {
  id?: number;
  no?: string;
  category?: string;
  customer?: CustomerVo;
  description?: string;
  styleNo?: string;
  requiredDeliveryDate?: string;
  status?: string;
  remark?: string;
}
