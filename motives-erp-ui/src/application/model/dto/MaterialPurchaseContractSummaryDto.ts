import type { MaterialVo } from "../vo/MaterialVo";

export interface MaterialPurchaseContractSummaryDto {
  id?: number;
  version?: number;
  materialId?: number;
  material?: MaterialVo;
  quantity?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
}
