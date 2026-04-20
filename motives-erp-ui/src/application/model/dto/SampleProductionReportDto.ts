export interface SampleProductionReportDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  sampleProductionScheduleId?: number;
  reportDate?: string;
  quantity?: number;
  remark?: string;
}
