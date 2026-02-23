import type { SupplierVo } from "../vo/SupplierVo";
import type { MaterialPurchaseContractVo } from "../vo/MaterialPurchaseContractVo";
import type { MaterialPurchaseReceiptItemDto } from "./MaterialPurchaseReceiptItemDto";

export interface MaterialPurchaseReceiptDto {
  id?: number;
  version?: number;
  supplierId?: number;
  supplier?: SupplierVo;
  materialCategory?: string;
  no?: string;
  receiveDate?: string;
  receiver?: string;
  remark?: string;
  contractNo?: string;
  contractId?: number;
  contract?: MaterialPurchaseContractVo;
  status?: string;
  items?: MaterialPurchaseReceiptItemDto[];
  createAt?: string;
  updateAt?: string;
}
