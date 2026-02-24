import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { ProductionContractItemFeeDto } from '@/application/model/dto/ProductionContractItemFeeDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';

export interface ProductionContractItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  scheduleId?: number;
  bulkOrderId?: number;
  unitPrice?: number;
  quantity?: number;
  totalAmount?: number;
  extraAmount?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  schedule?: Partial<ProductionScheduleDto>;
  fees?: Array<ProductionContractItemFeeDto>;
}