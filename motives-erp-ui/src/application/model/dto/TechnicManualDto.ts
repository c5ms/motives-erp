import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import TechnicManualStatus from "@/application/model/enums/TechnicManualStatus.ts";

export default interface TechnicManualDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  remark?: string;
  techDescription?: string;
  attachments?: number[];
  status?: string;
  createAt?: string;
  updateAt?: string;
}
