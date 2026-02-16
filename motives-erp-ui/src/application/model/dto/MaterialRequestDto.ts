import type MaterialVo from "../vo/MaterialVo";
import type CustomerVo from "../vo/CustomerVo";
import type BulkMaterialVo from "../vo/BulkMaterialVo.ts";
import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type SupplierVo from "../vo/SupplierVo";
import type MaterialPurchaseOrderVo from "../vo/MaterialPurchaseOrderVo.ts";
import type MaterialPlanItemDto from "./MaterialPlanItemDto";

export default interface MaterialRequestDto {
  id?: number;
  version: number;
  material?: MaterialVo;
  supplier?: SupplierVo;
  demandQty?: number;
  purchaseQty?: number;
  transferQty?: number;
  pendingQty?: number;
  bulkMaterial?: BulkMaterialVo;
  customer?: CustomerVo;
  styleNo?: string;
  bulkOrder?: BulkOrderVo;
  purchaseOrder?: MaterialPurchaseOrderVo;
  purpose?: string;
  isCompleted?: boolean;
  isCompletable?: boolean;
  items?: MaterialPlanItemDto[];
}
