import type { SampleGarmentInboundItemDto } from '../dto/SampleGarmentInboundItemDto';

export interface SampleGarmentInboundItemCommand {
  id?: number;
  styleId?: number;
  color?: string;
  size?: string;
  qty?: number;
  sampleGarmentType?: string | null;
  customerId?: number;
  unitPrice?: number;
  composition?: string;
}

export interface SampleGarmentInboundCommand {
  id?: number;
  warehouseId?: number;
  reason?: string;
  items: SampleGarmentInboundItemCommand[];
}