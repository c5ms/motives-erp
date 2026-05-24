import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import ExportOrderStatus from '@/application/model/enums/ExportOrderStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(request: ExportOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ExportOrderStatus.DRAFT.name)]);
}

function canDelete(request: ExportOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ExportOrderStatus.DRAFT.name)]);
}

function canSubmit(request: ExportOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ExportOrderStatus.DRAFT.name)]);
}

function canRevoke(request: ExportOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ExportOrderStatus.SUBMITTED.name)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
