import type { MaterialPurchaseContractItemVo } from "../vo/MaterialPurchaseContractItemVo"

export interface PurchaseShipmentItemDto {
  id?: number;
  version?: number;
  purchaseShipmentId?: number;
  purchaseContractItemId?: number;
  purchaseContractItem?: MaterialPurchaseContractItemVo;
  qty?: number;
  remark?: string;
}

