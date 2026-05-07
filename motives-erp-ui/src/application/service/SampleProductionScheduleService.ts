import type { SampleProductionScheduleDto } from '@/application/model/dto/SampleProductionScheduleDto';
import SampleProductionScheduleStatus from '@/application/model/enums/SampleProductionScheduleStatus.ts';

function canEdit(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.PENDING.name;
}

function isScheduled(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.SCHEDULED.name;
}

function canStartReceiving(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.SCHEDULED.name;
}

function canConfirmReceive(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.RECEIVING.name;
}

function canStartProduction(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.RECEIVED.name;
}

function canQualityCheck(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.IN_PRODUCTION.name;
}

function canComplete(schedule: SampleProductionScheduleDto) {
  return schedule?.status === SampleProductionScheduleStatus.QUALITY_CHECK.name;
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
  canStartReceiving,
  canConfirmReceive,
  canStartProduction,
  canQualityCheck,
  canComplete,
  canReport,
  showReportPanel,
};
