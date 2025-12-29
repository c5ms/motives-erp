import type CustomerVo from "./CustomerVo";

export default interface BulkOrderVo {
  id?: number;
  no?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  styleNo?: string;
  orderDate?: string;
  deliveryDate?: string;
  totalQuantity?: number;
  unit?: string;
}

