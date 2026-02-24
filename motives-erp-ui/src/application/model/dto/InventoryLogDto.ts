export interface InventoryLogDto {
  id?: number;
  inventoryId?: number;
  way?: InventoryLogWay;
  operation?: InventoryLogOperation;
  logTime?: string;
  changeQty?: number;
}