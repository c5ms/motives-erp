import type { SampleGarmentOutboundDto } from '@/application/model/dto/SampleGarmentOutboundDto.ts';
import { isExisting } from '@/framework/util/Checks.ts';

function canDelete(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT';
}

function canEdit(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return true;
  return dto.status === 'DRAFT' || dto.status === 'REJECTED';
}

function canSubmit(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'DRAFT' || dto.status === 'REJECTED';
}

function canWithdraw(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canApprove(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canReject(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'SUBMITTED';
}

function canComplete(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'APPROVED';
}

function canUpdateTrackingNos(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'EXECUTED' || dto.status === 'RECEIVED';
}

function canReceive(dto: SampleGarmentOutboundDto) {
  if (!isExisting(dto.id)) return false;
  return dto.status === 'EXECUTED';
}

function canClose(dto: SampleGarmentOutboundDto) {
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
  canUpdateTrackingNos,
  canReceive,
  canClose,
};