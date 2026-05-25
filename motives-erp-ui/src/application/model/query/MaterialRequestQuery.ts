export interface MaterialRequestQuery {
  customerId?: number;
  materialName?: string;
  bulkOrderId?: number;
  bulkMaterialId?: number;
  purchaseCompleted?: boolean;
  bulkOrderNo?: string;
  styleId?: number;
  supplierId?: number;
  positionIds?: Array<number>;
  category?: string;
  factoryId?: number;
  isReady?: boolean;
}
