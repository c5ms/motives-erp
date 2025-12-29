import type MaterialPlanItemVo from "../vo/MaterialPlanItemVo";
import type BulkOrderItemVo from "../vo/BulkOrderItemVo.ts";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";

export default interface MaterialScheduleItemDto {
  id?: number;
  scheduleId?: number;
  planItemId?: number;
  planItem?: MaterialPlanItemVo;
  bulkOrderItemId?: number;
  bulkOrderItem?: BulkOrderItemVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  quantity?: number;
  unitPrice?: number;
  supplierMaterialColor?: string;
  supplierMaterialSize?: string;
  materialCategory?: string;
}
