import type { TransportOrderDto } from '@/application/model/dto/TransportOrderDto';
import TransportOrderStatus from '@/application/model/enums/TransportOrderStatus';
import TransportMode from '@/application/model/enums/TransportMode';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

// 规则：草稿状态可编辑、可删除、可完成
function canEdit(order: TransportOrderDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, TransportOrderStatus.DRAFT.name)]);
}

function canDelete(order: TransportOrderDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, TransportOrderStatus.DRAFT.name)]);
}

function canComplete(order: TransportOrderDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, TransportOrderStatus.DRAFT.name)]);
}

// 规则：已完成状态可录入实际费用
function canAddFee(order: TransportOrderDto) {
  return isExisting(order?.id);
}

function canEditFee(order: TransportOrderDto) {
  return isExisting(order?.id);
}

function canDeleteFee(order: TransportOrderDto) {
  return isExisting(order?.id);
}

function canCreate() {
  return true;
}

function getStatusLabel(status: string | undefined): string {
  if (!status) return '-';
  const item = Object.values(TransportOrderStatus).find(s => s.name === status);
  return item?.label || status;
}

function getTransportModeLabel(mode: string | undefined): string {
  if (!mode) return '-';
  const item = Object.values(TransportMode).find(m => m.name === mode);
  return item?.label || mode;
}

export default {
  canCreate,
  canEdit,
  canDelete,
  canComplete,
  canAddFee,
  canEditFee,
  canDeleteFee,
  getStatusLabel,
  getTransportModeLabel,
};