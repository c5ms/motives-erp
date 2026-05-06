import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { VasBomItemDto } from '@/application/model/dto/VasBomItemDto.ts';

export interface MaterialRequestItemDto {
  id?: number;
  materialRequestId?: number;
  demandQty?: number;
  purchaseConsumption?: number;
  bulkOrderId?: number;
  bulkMaterialId?: number;
  bulkOrderItemId?: number;
  bulkOrderItem?: Partial<BulkOrderItemDto>;
  vasBomItemId?: number;
  vasBomItem?: Partial<VasBomItemDto>;
  customerId?: number;
  styleId?: number;
  style?: Partial<StyleDto>;
}
