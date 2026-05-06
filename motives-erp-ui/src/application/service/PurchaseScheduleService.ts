import type { PurchaseScheduleDto } from '@/application/model/dto/PurchaseScheduleDto';
import PurchaseScheduleStatus from '@/application/model/enums/PurchaseScheduleStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(purchaseSchedule: PurchaseScheduleDto) {
  return allTrue([isExisting(purchaseSchedule.id), isExisting(purchaseSchedule.requestId), isStatusEqual(purchaseSchedule.status, PurchaseScheduleStatus.CONTRACT_PENDING.name)]);
}

function canDelete(purchaseSchedule: PurchaseScheduleDto) {
  return allTrue([isExisting(purchaseSchedule.id), isStatusEqual(purchaseSchedule.status, PurchaseScheduleStatus.CONTRACT_PENDING.name)]);
}

export default {
  canEdit,
  canDelete,
};
