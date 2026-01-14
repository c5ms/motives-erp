import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type MaterialPreparationItemDto from "@/application/model/dto/MaterialPreparationItemDto.ts";
import type MaterialPreparationStatus from "@/application/model/enums/MaterialPreparationStatus.ts";

export default interface MaterialPreparationDto {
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
  items?: MaterialPreparationItemDto[];
  createAt?: string;
  updateAt?: string;
  remark?: string;
}


