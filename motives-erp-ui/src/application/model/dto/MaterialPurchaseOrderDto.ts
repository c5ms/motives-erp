import type { CustomerVo } from "@/application/model/vo/CustomerVo"
import type { MaterialPurchaseOrderItemDto } from "@/application/model/dto/MaterialPurchaseOrderItemDto.ts";

export interface MaterialPurchaseOrderDto {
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
  items?: MaterialPurchaseOrderItemDto[];
  createAt?: string;
  updateAt?: string;
  remark?: string;
}
