export interface SampleProductionReportDto {
  id?: number;
  version?: number;
  sampleProductionScheduleId?: number;
  reportDate?: string | null;
  quantity?: number | null;
  remark?: string | null;
}
