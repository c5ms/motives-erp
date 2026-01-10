export default interface InventoryQuery {
  status?: string;
  type?: string;
  materialId?: number;
  styleId?: number;
  bulkOrderId?: number;
  purchaseOrderId?: number;
  supplierId?: number;
  departmentId?: number;
  factoryId?: number;
  warehouseId?: number;
  empty?: boolean;
  shared?: boolean;
  locked?: boolean;
}

