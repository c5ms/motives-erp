export interface ProductionMaterialRequestQuery {
  factoryId?: number;
  customerId?: number;
  styleId?: number;
  bulkOrderNo?: string;
  supplierId?: number;
  isReady?: boolean;
}
