import type {MaterialVo} from "../vo/MaterialVo";
import type {SupplierMaterialVo} from "../vo/SupplierMaterialVo";

export interface MaterialPurchaseDetailDto {
  id?: number;
  version?: number;
  materialRequirementId?: number;
  salesOrderId?: number;
  salesOrderItemId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  quantity?: number;
  price?: number;
  materialPurchaseItemId?: number;
}

