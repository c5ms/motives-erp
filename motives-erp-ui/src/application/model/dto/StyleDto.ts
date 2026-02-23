import type { CustomerVo } from "@/application/model/vo/CustomerVo";

export interface StyleDto {
  id?: number;
  version?: number;
  customerId?: number;
  customer?: CustomerVo;
  customerStyleNo?: string;
  styleSeason?: string;
  styleYear?: number;
  styleName?: string;
  styleDescription?: string;
  remark?: string;
  status?: string;
  styleImageUrl?: string;
}
