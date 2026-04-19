export interface MaterialRequestQuery {
  customerId?: number;
  materialName?: string;
  bulkOrderId?: number;
  bulkMaterialId?: number;
  purchaseCompleted?: boolean;
  bulkOrderNo?: string;
  styleId?: number;
  supplierId?: number;
  purchasePositionIds?: number[];
  category?: string;
}
