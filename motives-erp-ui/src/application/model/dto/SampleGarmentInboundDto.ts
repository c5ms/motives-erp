import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { SampleGarmentInboundLineDto } from '@/application/model/dto/SampleGarmentInboundLineDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { WarehouseDto } from '@/application/model/dto/WarehouseDto.ts';

export type { SampleGarmentInboundLineDto } from '@/application/model/dto/SampleGarmentInboundLineDto.ts';

export interface SampleGarmentInboundDto {
  id?: number;
  no?: string;
  source?: string;
  status?: string;
  styleId?: number;
  style?: Partial<StyleDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  warehouseId?: number;
  warehouse?: Partial<WarehouseDto>;
  remark?: string;
  lines?: Array<SampleGarmentInboundLineDto>;
}
