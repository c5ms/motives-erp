export interface InventoryQuery {
  excludeInventoryIds?: number[];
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
  styleNo?: string;
}
