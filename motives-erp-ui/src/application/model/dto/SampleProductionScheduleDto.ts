import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto.ts';
import type { SampleProductionReportDto } from '@/application/model/dto/SampleProductionReportDto.ts';

export interface SampleProductionScheduleDto {
  id?: number;
  sampleOrderId?: number;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  requiredDeliveryDate?: string;
  status?: string;
  producedQuantity?: number;
  sampleOrder?: Partial<SampleOrderDto>;
  reports?: Array<SampleProductionReportDto>;
}
