import type { SampleGarmentBorrowDto } from '@/application/model/dto/SampleGarmentDto';
import { isExisting } from '@/framework/util/Checks.ts';
import SampleGarmentBorrowStatus from '@/application/model/enums/SampleGarmentBorrowStatus.ts';

function canDelete(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === SampleGarmentBorrowStatus.DRAFT.name 
    || dto.status === SampleGarmentBorrowStatus.SUBMITTED.name;
}

function canSubmit(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === SampleGarmentBorrowStatus.DRAFT.name;
}

function canComplete(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === SampleGarmentBorrowStatus.SUBMITTED.name;
}

function canConfirmReceived(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === SampleGarmentBorrowStatus.BORROWED.name;
}

function canGiveBack(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === SampleGarmentBorrowStatus.RECEIVED.name;
}

function canConfirmLost(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === SampleGarmentBorrowStatus.RECEIVED.name;
}

function canExtendDueDate(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === SampleGarmentBorrowStatus.RECEIVED.name;
}

function canEdit(dto: SampleGarmentBorrowDto) {
  // 新增时（id不存在）可以编辑
  if (!isExisting(dto.id)) return true;
  // 更新时，只有草稿状态可编辑
  return dto.status === SampleGarmentBorrowStatus.DRAFT.name;
}

export default {
  canDelete,
  canSubmit,
  canComplete,
  canConfirmReceived,
  canGiveBack,
  canConfirmLost,
  canExtendDueDate,
  canEdit,
};