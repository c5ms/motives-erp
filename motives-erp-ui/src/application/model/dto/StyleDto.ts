import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type StyleStatus from "@/application/model/enums/StyleStatus.ts";

export default interface StyleDto {
  id?: number;
  version?: number;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  styleName?: string;
  styleDescription?: string;
  remark?: string;
  status?: keyof typeof StyleStatus;
}
