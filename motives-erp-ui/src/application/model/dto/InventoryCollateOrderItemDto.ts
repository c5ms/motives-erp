import type InventoryDto from "./InventoryDto";

export default interface InventoryCollateOrderItemDto {
  id?: number;
  inventoryId?: number;
  inventory?: InventoryDto;
  quantity?: number;
}
