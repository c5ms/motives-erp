import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type MaterialPrepOrderItemDto from "@/application/model/dto/MaterialPrepOrderItemDto.ts";
import type MaterialPreparationStatus from "@/application/model/enums/MaterialPrepOrderStatus.ts";

export default interface materialPrepOrderDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  season?: string;
  category?: string;
  purpose?: string;
  status?: string;
  items?: MaterialPrepOrderItemDto[];
  createAt?: string;
  updateAt?: string;
  remark?: string;
}


