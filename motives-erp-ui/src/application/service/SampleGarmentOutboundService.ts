import type { SampleGarmentOutboundDto } from '@/application/model/dto/SampleGarmentDto.ts';
import { isExisting } from '@/framework/util/Checks.ts';

function canDelete(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canSubmit(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canWithdraw(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canComplete(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canConfirm(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'COMPLETED';
}

function canEdit(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return true;
  return dto.status === 'DRAFT';
}

export default {
  canDelete,
  canSubmit,
  canWithdraw,
  canComplete,
  canConfirm,
  canEdit,
};