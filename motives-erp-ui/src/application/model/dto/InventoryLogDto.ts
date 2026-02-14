export default interface InventoryLogDto {
  id?: number;
  inventoryId?: number;
  way?: string;
  operation?: string;
  logTime?: string;
  changeQty?: number;
}
