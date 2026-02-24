import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

export interface ProductionSettlementItemDto {
  id?: number;
  settlementId?: number;
  bulkOrderId?: number;
  productionItemId?: number;
  settledQuantity?: number;
  quantity?: number;
  price?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  settlementOrderItemId?: number;
  adjustedPrice?: number;
  adjustedQuantity?: number;
  adjustedRemark?: string;
}