import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface ProductionTransferDto {
  id?: number;
  no?: string;
  fromScheduleId?: number;
  fromSchedule?: Partial<ProductionScheduleDto>;
  toScheduleId?: number;
  toSchedule?: Partial<ProductionScheduleDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  fromFactoryId?: number;
  fromFactory?: Partial<FactoryDto>;
  toFactoryId?: number;
  toFactory?: Partial<FactoryDto>;
  transferMode?: string;
  transferReason?: string;
  deliveryDate?: string;
  unitPrice?: number;
  currency?: string;
  emlHeadId?: number;
  emlHead?: Partial<SasNptsEmlHeadDto>;
  extraTransferAmount?: number;
  status?: string;
}
