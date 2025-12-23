import type MaterialPurchaseDetailDto  from "./MaterialPurchaseDetailDto";

export default interface MaterialPurchaseItemDto {
  id?: number;
  version?: number;
  materialPlanId?: string;
  salesOrderId?: number;
  materialCategory?: string;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  quantity?: number;
  materialPurchaseOrderId?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  salesOrderNo?: string;
  salesOrderCustomerOrderNo?: string;
  salesOrderStyleNo?: string;
  details?: MaterialPurchaseDetailDto[];
}

