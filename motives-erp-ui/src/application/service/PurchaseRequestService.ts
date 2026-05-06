import type { PurchaseRequestDto } from '@/application/model/dto/PurchaseRequestDto';
import PurchaseRequestStatus from '@/application/model/enums/PurchaseRequestStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(order: PurchaseRequestDto) {
  return isStatusEqual(order?.status, PurchaseRequestStatus.DRAFT);
}

function canDelete(order: PurchaseRequestDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, PurchaseRequestStatus.DRAFT)]);
}

function canSubmit(order: PurchaseRequestDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, PurchaseRequestStatus.DRAFT)]);
}

function canRevoke(order: PurchaseRequestDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, PurchaseRequestStatus.EFFECTIVE)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
