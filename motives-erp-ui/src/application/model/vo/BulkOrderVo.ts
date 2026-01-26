export default interface BulkOrderVo {
  id?: number;
  no?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  styleNo?: string;
  color?: string;
  styleDescription?: string;
  orderDate?: string;
  deliveryDate?: string;
  totalQuantity?: number;
  unit?: string;
}

