import type MaterialVo from "../vo/MaterialVo";
import type SupplierVo from "../vo/SupplierVo";
import type BulkOrderVo from "../vo/BulkOrderVo";

export default interface FactoryMaterialReturnItemDto {
  id?: number;
  version?: number;
  inventoryId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  bulkMaterialId?: number;
  currentStockQty?: number;
  productionUseQty?: number;
  remainderQty?: number;
  actualStockQty?: number;
  remainderRatio?: number;
  remark?: string;
}
