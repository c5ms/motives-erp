import type { SampleProductionScheduleDto } from '@/application/model/dto/SampleProductionScheduleDto';
import SampleProductionScheduleStatus from '@/application/model/enums/SampleProductionScheduleStatus.ts';

function canEdit(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.PENDING.name;
}

function isScheduled(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.SCHEDULED.name;
}

function canComplete(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.SCHEDULED.name;
}

function canReport(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.SCHEDULED.name;
}

function showReportPanel(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.SCHEDULED.name || schedule?.status === SampleProductionScheduleStatus.COMPLETED.name;
}

export default {
  canEdit,
  isScheduled,
  canComplete,
  canReport,
  showReportPanel,
};
