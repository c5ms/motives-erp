import type { SampleGarmentInboundItemDto } from './SampleGarmentInboundItemDto';

export interface SampleGarmentInboundDto {
  id?: number;
  no?: string;
  status?: string;
  warehouseId?: number;
  warehouse?: { id: number; name: string };
  reason?: string;
  items?: SampleGarmentInboundItemDto[];
}