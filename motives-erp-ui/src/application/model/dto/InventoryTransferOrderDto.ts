import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { InventoryTransferOrderItemDto } from '@/application/model/dto/InventoryTransferOrderItemDto.ts';

export interface InventoryTransferOrderDto {
  id?: number;
  no?: string;
  type?: string;
  styleNo?: string;
  sourceLocationType?: string;
  sourceFactoryId?: number;
  sourceFactory?: Partial<FactoryDto>;
  targetFactoryId?: number;
  targetFactory?: Partial<FactoryDto>;
  quantity?: number;
  status?: string;
  remark?: string;
  items?: Array<InventoryTransferOrderItemDto>;
  createAt?: string;
}