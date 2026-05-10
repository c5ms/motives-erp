import type { StyleDto } from './StyleDto';
import type { CustomerDto } from './CustomerDto';

export interface SampleGarmentInboundItemDto {
  id?: number;
  styleId?: number;
  style?: StyleDto;
  color?: string;
  size?: string;
  qty?: number;
  sampleGarmentType?: string | null;
  customerId?: number;
  customer?: CustomerDto;
  unitPrice?: number;
  composition?: string;
  locationRemark?: string;
}