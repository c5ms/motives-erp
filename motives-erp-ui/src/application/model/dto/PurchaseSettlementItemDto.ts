import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export interface PurchaseSettlementItemDto {
  id?: number;
  settlementId?: number;
  bulkOrderId?: number;
  purchaseItemId?: number;
  settledQuantity?: number;
  quantity?: number;
  price?: number;
  receivedQty?: number;
  returnedQty?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  settlementOrderItemId?: number;
  adjustedPrice?: number;
  adjustedQuantity?: number;
  adjustedRemark?: string;
  material?: Partial<MaterialDto>;
}