import type { SampleGarmentBorrowDto } from '@/application/model/dto/SampleGarmentBorrowDto.ts';
import { isExisting } from '@/framework/util/Checks.ts';

function canDelete(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canEdit(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return true;
  return dto.status === 'DRAFT';
}

function canSubmit(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canApprove(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'EFFECTIVE';
}

function canComplete(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'APPROVED';
}

function canReturn(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'APPROVED' && (dto.unreturnedQty || 0) > 0;
}

function canLost(dto: SampleGarmentBorrowDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'APPROVED' && (dto.unreturnedQty || 0) > 0;
}

export default {
  canDelete,
  canEdit,
  canSubmit,
  canApprove,
  canComplete,
  canReturn,
  canLost,
};
