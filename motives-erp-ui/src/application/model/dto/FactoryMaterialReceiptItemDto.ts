import type BulkOrderVo from "../vo/BulkOrderVo";
import type MaterialVo from "../vo/MaterialVo";
import type SupplierVo from "../vo/SupplierVo";
import type MaterialScheduleVo from "../vo/MaterialScheduleVo";

export default interface FactoryMaterialReceiptItemDto {
  id?: number;
  version?: number;
  scheduleId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  receiveQty?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  bulkMaterialId?: number;
  remark?: string;
  schedule?: MaterialScheduleVo;
}
