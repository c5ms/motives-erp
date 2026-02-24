import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ProductionMaterialReturnItemDto } from '@/application/model/dto/ProductionMaterialReturnItemDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';

export interface ProductionMaterialReturnDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  productionScheduleId?: number;
  productionSchedule?: Partial<ProductionScheduleDto>;
  status?: string;
  items?: Array<ProductionMaterialReturnItemDto>;
}