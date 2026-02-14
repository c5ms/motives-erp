export default interface MaterialPurchaseVo {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  deliveryDate?: string;
  scheduleQty?: number;
  effectiveQty?: number;
  receivedQty?: number;
  returnedQty?: number;
  unitPrice?: number;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  status?: string;
  purpose?: string;
  materialColor?: string;
  materialSize?: string;
  remark?: string;
}
