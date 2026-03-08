export interface InventoryQuery {
  excludeInventoryIds?: string;
  status?: string;
  source?: string;
  type?: string;
  materialId?: number;
  supplierId?: number;
  factoryId?: number;
  empty?: boolean;
  shared?: boolean;
  locked?: boolean;
  materialName?: string;
  bulkOrderNo?: string;
  styleId?: number;
}
