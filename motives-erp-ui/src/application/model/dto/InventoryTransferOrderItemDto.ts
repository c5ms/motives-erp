import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { InventoryDto } from '@/application/model/dto/InventoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface InventoryTransferOrderItemDto {
  id?: number;
  sourceInventoryId?: number;
  targetInventoryId?: number;
  targetInventory?: InventoryDto;
  materialTransferId?: number;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseOrderId?: number;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  materialId?: number;
  material?: Partial<MaterialDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  quantity?: number;
}