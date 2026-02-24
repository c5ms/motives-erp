import type { InventoryDto } from '@/application/model/dto/InventoryDto.ts';

export interface InventoryCollateOrderItemDto {
  id?: number;
  inventoryId?: number;
  inventory?: InventoryDto;
  quantity?: number;
}
