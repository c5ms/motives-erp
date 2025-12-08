export interface MaterialRequirementVo {
  id?: number;
  orderId?: number;
  orderItemId?: number;
  orderMaterialId?: number;
  executionId?: number;
  materialCategory?: string;
  styleNo?: string;
  color?: string;
  size?: string;
  demandQty?: number;
  acquiredQty?: number;
  purchasableQty?: number;
  status?: string;
}
