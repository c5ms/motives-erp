import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import DeliveryRequestStatus from '@/application/model/enums/DeliveryRequestStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(request: DeliveryRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, DeliveryRequestStatus.DRAFT.name)]);
}

function canDelete(request: DeliveryRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, DeliveryRequestStatus.DRAFT.name)]);
}

function canSubmit(request: DeliveryRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, DeliveryRequestStatus.DRAFT.name)]);
}

function canRevoke(request: DeliveryRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, DeliveryRequestStatus.EFFECTIVE.name)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
