import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface MaterialRequestItemDto {
  id?: number;
  planId?: number;
  demandQty?: number;
  materialConsumption?: number;
  bulkOrderId?: number;
  bulkMaterialId?: number;
  bulkOrderItemId?: number;
  bulkOrderItem?: Partial<BulkOrderItemDto>;
  customerId?: number;
  styleId?: number;
  style?: Partial<StyleDto>;
}