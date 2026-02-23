import type { CustomerVo } from "@/application/model/vo/CustomerVo"

export interface BulkTechnicDto {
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
