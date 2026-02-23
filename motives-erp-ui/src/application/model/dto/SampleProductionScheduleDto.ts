import type { FactoryVo } from "../vo/FactoryVo";
import type { SampleOrderVo } from "../vo/SampleOrderVo";
import type { SampleProductionReportDto } from "./SampleProductionReportDto";

export interface SampleProductionScheduleDto {
  id?: number;
  sampleOrderId?: number;
  factoryId?: number;
  factory?: FactoryVo;
  requiredDeliveryDate?: string | null;
  status?: string;
  producedQuantity?: number;
  sampleOrder?: SampleOrderVo;
  reports?: SampleProductionReportDto[];
}
