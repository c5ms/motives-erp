import type MaterialPlanItemVo from "../vo/MaterialPlanItemVo";
import type SalesOrderItemVo from "../vo/SalesOrderItemVo";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";

export default interface MaterialScheduleItemDto {
  id?: number;
  scheduleId?: number;
  planItemId?: number;
  planItem?: MaterialPlanItemVo;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  quantity?: number;
  unitPrice?: number;
  supplierMaterialColor?: string;
  supplierMaterialSize?: string;
  materialCategory?: string;
}
