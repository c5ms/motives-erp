import type { BulkBomDto } from '@/application/model/dto/BulkBomDto.ts';
import type { BulkMaterialDto } from '@/application/model/dto/BulkMaterialDto.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';
import type { VasBomDto } from '@/application/model/dto/VasBomDto.ts';
import type { VasBomItemDto } from '@/application/model/dto/VasBomItemDto.ts';

export interface ProductionMaterialRequestDto {
  id?: number;
  version?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplier?: Partial<SupplierDto>;
  productionDemandQty?: number;
  purchaseDemandQty?: number;
  receivedQty?: number;
  isReady?: boolean;
  bulkMaterial?: Partial<BulkMaterialDto>;
  bulkBom?: Partial<BulkBomDto>;
  vasBom?: Partial<VasBomDto>;
  vasBomItem?: Partial<VasBomItemDto>;
  customer?: Partial<CustomerDto>;
  style?: Partial<StyleDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  factory?: Partial<FactoryDto>;
  schedule?: Partial<ProductionScheduleDto>;
  items?: Array<ProductionMaterialRequestItemDto>;
  returnId?: number;
  expectedConsumeQty?: number;
  expectedRemainQty?: number;
  actualRemainQty?: number;
  actualConsumeQty?: number;
  businessRemark?: string;
  factoryRemark?: string;
}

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
