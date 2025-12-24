import type MaterialVo  from "../vo/MaterialVo";
import type SupplierMaterialVo  from "../vo/SupplierMaterialVo";
import type SalesOrderItemVo from "../vo/SalesOrderItemVo";
import type SalesOrderVo from "../vo/SalesOrderVo";

export default interface MaterialPurchaseDetailDto {
  id?: number;
  version?: number;
  materialRequirementId?: number;
  salesOrderId?: number;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  salesOrder?: SalesOrderVo;
  materialId?: number;
  material?: MaterialVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  quantity?: number;
  price?: number;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  materialPurchaseItemId?: number;
}

