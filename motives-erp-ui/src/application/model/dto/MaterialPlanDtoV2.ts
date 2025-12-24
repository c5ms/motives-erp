import type MaterialVo from "../vo/MaterialVo";
import type CustomerVo from "../vo/CustomerVo";
import type SalesOrderMaterialVo from "../vo/SalesOrderMaterialVo";
import type SalesOrderVo from "../vo/SalesOrderVo";
import type MaterialPlanItemDto from "./MaterialPlanItemDto";

export default interface MaterialPlanDtoV2 {
  id?: number;
  materialId?: number;
  material?: MaterialVo;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  salesOrderMaterialId?: number;
  salesOrderMaterial?: SalesOrderMaterialVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  purchaseCompleted?: boolean;
  materialCategory?: string;
  specification?: string;
  composition?: string;
  width?: string;
  gramWeight?: number;
  items?: MaterialPlanItemDto[];
}
