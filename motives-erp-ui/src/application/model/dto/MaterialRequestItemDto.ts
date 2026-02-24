import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';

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
}