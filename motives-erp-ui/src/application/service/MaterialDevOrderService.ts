import type { MaterialDevOrderDto } from '@/application/model/dto/MaterialDevOrderDto';
import { allTrue, anyTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';
import MaterialDevOrderStatus from '@/application/model/enums/MaterialDevOrderStatus.ts';

function canEdit(row: MaterialDevOrderDto) {
  return anyTrue([!row?.id, isStatusEqual(row?.status, MaterialDevOrderStatus.DRAFT)]);
}

function canDelete(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialDevOrderStatus.DRAFT)]);
}

function canSubmit(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialDevOrderStatus.DRAFT)]);
}

function canStart(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialDevOrderStatus.PENDING)]);
}

function canComplete(row: MaterialDevOrderDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, MaterialDevOrderStatus.ONGOING)]);
}

function canWithdraw(row: MaterialDevOrderDto) {
  return anyTrue([
    isStatusEqual(row?.status, MaterialDevOrderStatus.PENDING),
    isStatusEqual(row?.status, MaterialDevOrderStatus.COMPLETED)
  ]);
}

function canHandle(row: MaterialDevOrderDto) {
  return isStatusEqual(row?.status, MaterialDevOrderStatus.ONGOING);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canStart,
  canComplete,
  canWithdraw,
  canHandle,
};
