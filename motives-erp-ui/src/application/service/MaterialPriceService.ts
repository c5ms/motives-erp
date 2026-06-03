import type { MaterialPriceDto } from '@/application/model/dto/MaterialPriceDto';
import { MaterialPriceStatus } from '@/application/model/enums/MaterialPriceStatus';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(price: MaterialPriceDto) {
  return !price.id || isStatusEqual(price.status, MaterialPriceStatus.DRAFT) || isStatusEqual(price.status, MaterialPriceStatus.REJECTED);
}

function canSubmit(price: MaterialPriceDto) {
  return allTrue([isExisting(price.id), isStatusEqual(price.status, MaterialPriceStatus.DRAFT)]);
}

function canApprove(price: MaterialPriceDto) {
  return allTrue([isExisting(price.id), isStatusEqual(price.status, MaterialPriceStatus.REVIEWING)]);
}

function canReject(price: MaterialPriceDto) {
  return allTrue([isExisting(price.id), isStatusEqual(price.status, MaterialPriceStatus.REVIEWING)]);
}

function canResubmit(price: MaterialPriceDto) {
  return allTrue([isExisting(price.id), isStatusEqual(price.status, MaterialPriceStatus.REJECTED)]);
}

function canEnable(price: MaterialPriceDto) {
  return allTrue([isExisting(price.id), isStatusEqual(price.status, MaterialPriceStatus.ENABLED), price.disabled === true]);
}

function canDisable(price: MaterialPriceDto) {
  return allTrue([isExisting(price.id), isStatusEqual(price.status, MaterialPriceStatus.ENABLED), price.disabled !== true]);
}

function canDelete(price: MaterialPriceDto) {
  return allTrue([isExisting(price.id), isStatusEqual(price.status, MaterialPriceStatus.DRAFT)]);
}

export default {
  canEdit,
  canSubmit,
  canApprove,
  canReject,
  canResubmit,
  canEnable,
  canDisable,
  canDelete,
};