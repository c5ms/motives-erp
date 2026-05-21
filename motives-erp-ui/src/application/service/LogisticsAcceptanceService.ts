import type { LogisticsAcceptanceDto } from '@/application/model/dto/LogisticsAcceptanceDto';
import LogisticsAcceptanceStatus from '@/application/model/enums/LogisticsAcceptanceStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(booking: LogisticsAcceptanceDto) {
  return isStatusEqual(booking?.status, LogisticsAcceptanceStatus.DRAFT.name);
}

function canDelete(booking: LogisticsAcceptanceDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, LogisticsAcceptanceStatus.DRAFT.name)]);
}

function canSubmit(booking: LogisticsAcceptanceDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, LogisticsAcceptanceStatus.DRAFT.name)]);
}

function canRevoke(booking: LogisticsAcceptanceDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, LogisticsAcceptanceStatus.EFFECTIVE.name)]);
}

function canAddRequests(booking: LogisticsAcceptanceDto) {
  return isStatusEqual(booking?.status, LogisticsAcceptanceStatus.DRAFT.name);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
  canAddRequests,
};
