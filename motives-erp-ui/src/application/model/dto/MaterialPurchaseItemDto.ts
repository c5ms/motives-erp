import type {MaterialPurchaseDetailDto} from "./MaterialPurchaseDetailDto";

export interface MaterialPurchaseItemDto {
  id?: number;
  version?: number;
  materialPlanId?: string;
  salesOrderId?: number;
  materialCategory?: string;
  demandQty?: number;
  acquiredQty?: number;
  materialPurchaseOrderId?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  details?: MaterialPurchaseDetailDto[];
}

