import type MaterialVo from "../vo/MaterialVo";
import type CustomerVo from "../vo/CustomerVo";
import type BulkMaterialVo from "../vo/BulkMaterialVo.ts";
import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type MaterialPlanItemDto from "./MaterialPlanItemDto";

export default interface MaterialPlanDto {
  id?: number;
  materialId?: number;
  material?: MaterialVo;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  bulkMaterialId?: number;
  bulkMaterial?: BulkMaterialVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  purchaseCompleted?: boolean;
  materialCategory?: string;
  specification?: string;
  composition?: string;
  width?: string;
  gramWeight?: number;
  items?: MaterialPlanItemDto[];
}
