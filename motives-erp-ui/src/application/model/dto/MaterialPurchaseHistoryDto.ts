import type MaterialVo from "../vo/MaterialVo";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type SupplierVo from "../vo/SupplierVo";

export default interface MaterialPurchaseHistoryDto {
  id?: number;
  material?: MaterialVo;
  supplier?: SupplierVo;
  supplierMaterial?: SupplierMaterialVo;
  quantity?: number;
  unitPrice?: number;
  currency?: string;
  contractNo?: string;
  customContractNo?: string;
  purchaseDate?: string;
}
