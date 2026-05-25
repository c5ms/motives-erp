import type { SampleGarmentInboundLineCommand } from '@/application/model/command/SampleGarmentInboundLineCommand.ts';

export interface SampleGarmentInboundCommand {
  id?: number;
  source?: string;
  customerId?: number;
  styleId?: number;
  warehouseId?: number;
  remark?: string;
  items?: Array<SampleGarmentInboundLineCommand>;
}
