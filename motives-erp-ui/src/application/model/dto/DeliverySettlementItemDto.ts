import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

export interface DeliverySettlementItemDto {
  id?: number;
  settlementId?: number;
  bulkOrderId?: number;
  deliveryItemId?: number;
  settledQuantity?: number;
  settledAmount?: number;
  quantity?: number;
  price?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  settlementOrderItemId?: number;
  adjustedPrice?: number;
  adjustedQuantity?: number;
  adjustedRemark?: string;
  feeType?: string;
  expectedAmount?: number;
  feeRemark?: string;
}
