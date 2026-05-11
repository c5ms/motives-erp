import type { SampleGarmentInboundDto } from '@/application/model/dto/SampleGarmentInboundDto';
import { isExisting } from '@/framework/util/Checks.ts';

function canDelete(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canSubmit(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canWithdraw(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canComplete(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canEdit(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return true;
  return dto.status === 'DRAFT';
}

export default {
  canDelete,
  canSubmit,
  canWithdraw,
  canComplete,
  canEdit,
};