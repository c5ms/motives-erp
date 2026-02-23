import type { MaterialVo } from "../vo/MaterialVo";
import type { CustomerVo } from "../vo/CustomerVo";
import type { BulkMaterialVo } from "../vo/BulkMaterialVo"
import type { BulkOrderVo } from "../vo/BulkOrderVo"
import type { SupplierVo } from "../vo/SupplierVo";
import type { MaterialPurchaseOrderVo } from "../vo/MaterialPurchaseOrderVo"
import type { MaterialPlanItemDto } from "./MaterialPlanItemDto";

export interface MaterialRequestDto {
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
