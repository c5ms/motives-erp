import type { CustomerVo } from "../vo/CustomerVo";
import type { StyleVo } from "../vo/StyleVo";

export interface SampleUsageDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleId?: number | null;
  style?: StyleVo | null;
  quantity?: number | null;
  purpose?: string;
  destination?: string | null;
  styleName?: string | null;
  issueDate?: string | null;
  status?: string;
  remark?: string | null;
  createAt?: string;
  updateAt?: string;
}
