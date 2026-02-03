import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type MaterialDevRequirementDto from "@/application/model/dto/MaterialDevRequirementDto.ts";
import type MaterialDevRecordDto from "@/application/model/dto/MaterialDevRecordDto.ts";

export default interface MaterialDevOrderDto {
  id?: number;
  version?: number;
  no?: string;
  category?: string;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  season?: string;
  remark?: string;
  status?: string;
  acceptedAt?: string;
  completedAt?: string;
  createAt?: string;
  updateAt?: string;
  requirements?: MaterialDevRequirementDto[];
  records?: MaterialDevRecordDto[];
}
