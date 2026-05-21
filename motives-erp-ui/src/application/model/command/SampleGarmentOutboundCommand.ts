import type { SampleGarmentOutboundLineCommand } from '@/application/model/command/SampleGarmentOutboundLineCommand.ts';

export interface SampleGarmentOutboundCommand {
  id?: number;
  warehouseId?: number;
  reason?: string;
  items?: Array<SampleGarmentOutboundLineCommand>;
}
