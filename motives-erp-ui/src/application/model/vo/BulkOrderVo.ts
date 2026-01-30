export default interface BulkOrderVo {
  id?: number;
  no?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  styleNo?: string;
  productName?: string;
  unitPrice?: number;
  currency?: string;
  color?: string;
  styleDescription?: string;
  orderDate?: string;
  deliveryDate?: string;
  totalQuantity?: number;
  unit?: string;
}

