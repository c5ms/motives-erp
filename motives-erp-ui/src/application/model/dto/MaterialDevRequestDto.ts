import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type MaterialDevApplyVo from "@/application/model/vo/MaterialDevApplyVo.ts";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";

export default interface MaterialDevRequestDto {
  id?: number;
  version?: number;
  applyId?: number;
  applyVo?: MaterialDevApplyVo;
  category?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  status?: string;
  developmentStartDate?: string;
  developmentCompletedDate?: string;
  completedMaterialId?: number;
  completedMaterial?: MaterialVo;
  remark?: string;
  createAt?: string;
  updateAt?: string;
}
