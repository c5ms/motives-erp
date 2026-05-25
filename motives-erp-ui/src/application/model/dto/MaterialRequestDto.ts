import type { BulkBomDto } from '@/application/model/dto/BulkBomDto.ts';
import type { BulkMaterialDto } from '@/application/model/dto/BulkMaterialDto.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialRequestItemDto } from '@/application/model/dto/MaterialRequestItemDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { PurchaseRequestDto } from '@/application/model/dto/PurchaseRequestDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialRequestDto {
  id?: number;
  version?: number;
  material?: Partial<MaterialDto>;
  supplier?: Partial<SupplierDto>;
  demandQty?: number;
  purchaseQty?: number;
  transferQty?: number;
  pendingQty?: number;
  bulkMaterial?: Partial<BulkMaterialDto>;
  bulkBom?: Partial<BulkBomDto>;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseRequest?: Partial<PurchaseRequestDto>;
  isPurchased?: boolean;
  isCustomerSpecified?: boolean;
  category?: string;
  items?: Array<MaterialRequestItemDto>;
  productionSchedule?: Partial<ProductionScheduleDto>;
  factory?: Partial<FactoryDto>;
  productionDemandQty?: number;
  purchaseDemandQty?: number;
  receivedQty?: number;
  isReady?: boolean;
}
