import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ProductionRequestDto } from '@/application/model/dto/ProductionRequestDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface ProductionReportDto {
  id?: number;
  reportDate?: string;
  planId?: number;
  plan?: Partial<ProductionRequestDto>;
  scheduleId?: number;
  schedule?: Partial<ProductionScheduleDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  contractId?: number;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  color?: string;
  remark?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  productionTeam?: string;
  registeredCount?: number;
  attendanceCount?: number;
  cuttingQuantity?: number;
  onlineQuantity?: number;
  offlineQuantity?: number;
  ironingQuantity?: number;
  packagingQuantity?: number;
}