import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type SysFileVo from "@/application/model/vo/SysFileVo.ts";
import TechnicManualStatus from "@/application/model/enums/TechnicManualStatus.ts";

export default interface TechnicManualDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  remark?: string;
  description?: string;
  fileIds?: number[];
  status?: string;
  createAt?: string;
  updateAt?: string;
}
