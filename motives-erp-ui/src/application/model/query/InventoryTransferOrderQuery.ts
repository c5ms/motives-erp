export interface InventoryTransferOrderQuery {
  no?: string;
  styleNo?: string;
  type?: string;
  sourceFactoryId?: number;
  targetFactoryId?: number;
  status?: string;
}