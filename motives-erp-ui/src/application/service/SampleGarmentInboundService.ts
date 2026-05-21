import type { SampleGarmentInboundDto } from '@/application/model/dto/SampleGarmentInboundDto.ts';
import { isExisting } from '@/framework/util/Checks.ts';

function canDelete(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canEdit(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return true;
  return dto.status === 'DRAFT' || dto.status === 'REJECTED';
}

function canSubmit(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT' || dto.status === 'REJECTED';
}

function canWithdraw(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canApprove(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canReject(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canComplete(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'APPROVED';
}

function canClose(dto: SampleGarmentInboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT' || dto.status === 'SUBMITTED';
}

export default {
  canDelete,
  canEdit,
  canSubmit,
  canWithdraw,
  canApprove,
  canReject,
  canComplete,
  canClose,
};