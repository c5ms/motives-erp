import type PurchaseContractItemVo from "../vo/PurchaseContractItemVo";

export interface PurchaseShipmentItemDto {
  id?: number;
  version?: number;
  purchaseShipmentId?: number;
  purchaseContractItemId?: number;
  purchaseContractItem?: PurchaseContractItemVo;
  qty?: number;
  remark?: string;
}

