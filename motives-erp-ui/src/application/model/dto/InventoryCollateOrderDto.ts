import type { InventoryCollateOrderItemDto } from '@/application/model/dto/InventoryCollateOrderItemDto.ts';

export interface InventoryCollateOrderDto {
  id?: number;
  no?: string;
  planStartDate?: string;
  planEndDate?: string;
  actualEndDate?: string;
  status?: string;
  remark?: string;
  items?: Array<InventoryCollateOrderItemDto>;
  createAt?: string;
  updateAt?: string;
}
