import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type MaterialDevOrderItemDto from "@/application/model/dto/MaterialDevOrderItemDto.ts";

export default interface MaterialSampleOrderDto {
  id?: number;
  version?: number;
  no?: string;
  styleNo?: string;
  category?: string;
  applyCategory?: string;
  customerId?: number;
  customer?: CustomerVo;
  customerDesignatedMaterial?: boolean;
  amount?: number;
  quantity?: number;
  expectedDeliveryDate?: string;
  currency?: string;
  businessRemark?: string;
  devRemark?: string;
  status?: string;
  createAt?: string;
  updateAt?: string;
  items?: MaterialDevOrderItemDto[];
}
