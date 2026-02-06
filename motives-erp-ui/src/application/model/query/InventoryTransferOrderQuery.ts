export default interface InventoryTransferOrderQuery {
  no?: string;
  type?: string;
  styleNo?: string;
  sourceFactoryId?: number;
  targetFactoryId?: number;
  status?: string;
}
