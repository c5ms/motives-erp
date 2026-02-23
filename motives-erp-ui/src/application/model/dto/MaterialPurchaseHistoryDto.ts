import type { MaterialVo } from "../vo/MaterialVo";
import type { SupplierVo } from "../vo/SupplierVo";
import type { MaterialPurchaseContractVo } from "../vo/MaterialPurchaseContractVo";

export interface MaterialPurchaseHistoryDto {
  id?: number;
  material?: MaterialVo;
  supplier?: SupplierVo;
  quantity?: number;
  unitPrice?: number;
  currency?: string;
  contract?: MaterialPurchaseContractVo;
  purchaseDate?: string;
}
