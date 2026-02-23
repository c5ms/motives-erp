import type { MaterialPurchaseReceiptVo } from "../vo/MaterialPurchaseReceiptVo";
import type { SupplierVo } from "../vo/SupplierVo";
import type { MaterialPurchaseReturnItemDto } from "./MaterialPurchaseReturnItemDto";

export interface MaterialPurchaseReturnDto {
  id?: number;
  version?: number;
  supplierId?: number;
  supplier?: SupplierVo;
  materialCategory?: string;
  no?: string;
  returnDate?: string;
  reason?: string;
  remark?: string;
  receiptId?: number;
  receipt?: MaterialPurchaseReceiptVo;
  status?: string;
  items?: MaterialPurchaseReturnItemDto[];
  createAt?: string;
  updateAt?: string;
}
