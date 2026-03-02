export interface InventoryTransferOrderQuery {
  no?: string;
  type?: string;
  sourceFactoryId?: number;
  targetFactoryId?: number;
  status?: string;
}