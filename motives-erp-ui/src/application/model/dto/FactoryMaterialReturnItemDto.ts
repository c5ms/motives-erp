import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface FactoryMaterialReturnItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  inventoryId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  bulkMaterialId?: number;
  currentStockQty?: number;
  productionUseQty?: number;
  remainderQty?: number;
  actualStockQty?: number;
  remainderRatio?: number;
  remark?: string;
}