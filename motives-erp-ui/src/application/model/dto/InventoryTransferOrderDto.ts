import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { InventoryTransferOrderItemDto } from '@/application/model/dto/InventoryTransferOrderItemDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface InventoryTransferOrderDto {
  id?: number;
  no?: string;
  type?: string;
  styleId?: number;
  style?: Partial<StyleDto>;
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