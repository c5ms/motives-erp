import type { SampleGarmentOutboundLineDto } from '@/application/model/dto/SampleGarmentOutboundLineDto.ts';
import type { WarehouseDto } from '@/application/model/dto/WarehouseDto.ts';

export type { SampleGarmentOutboundLineDto } from '@/application/model/dto/SampleGarmentOutboundLineDto.ts';

export interface SampleGarmentOutboundDto {
  id?: number;
  no?: string;
  status?: string;
  warehouseId?: number;
  warehouse?: Partial<WarehouseDto>;
  reason?: string;
  trackingNos?: string;
  confirmRemark?: string;
  lines?: Array<SampleGarmentOutboundLineDto>;
}
