import type {PurchaseOrderItemDto} from "./PurchaseOrderItemDto";

import type {CustomerVo} from "../vo/CustomerVo";

export interface PurchaseOrderDto {
  id?: number;
  version?: number;
  no?: string;
  materialCategory?: string;
  type?: string;
  status?: string;
  departmentId?: number;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  remark?: string;
  items?: PurchaseOrderItemDto[];
  createAt?: string;
  updateAt?: string;
}
