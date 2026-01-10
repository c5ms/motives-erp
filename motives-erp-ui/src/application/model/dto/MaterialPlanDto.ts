import type MaterialVo from "../vo/MaterialVo";
import type CustomerVo from "../vo/CustomerVo";
import type BulkMaterialVo from "../vo/BulkMaterialVo.ts";
import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type SupplierVo from "../vo/SupplierVo";
import type MaterialPreparationVo from "../vo/MaterialPreparationVo.ts";
import type MaterialPlanItemDto from "./MaterialPlanItemDto";

export default interface MaterialPlanDto {
  id?: number;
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
  preparation?: MaterialPreparationVo;
  purpose?: string;
  purchaseCompleted?: boolean;
  materialColor?: string;
  materialSize?: string;
  items?: MaterialPlanItemDto[];
}
