import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface ProductionMaterialRequestItemDto {
  id?: number;
  material?: Partial<MaterialDto>;
  supplier?: Partial<SupplierDto>;
  demandQty?: number;
  purchaseDemandQty?: number;
  productionConsumption?: number;
  purchaseConsumption?: number;
  bulkOrderItemId?: number;
  bulkOrderItem?: Partial<BulkOrderItemDto>;
}
