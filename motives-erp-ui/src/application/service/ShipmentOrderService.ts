import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import ShipmentOrderStatus from '@/application/model/enums/ShipmentOrderStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(request: ShipmentOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ShipmentOrderStatus.DRAFT.name)]);
}

function canDelete(request: ShipmentOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ShipmentOrderStatus.DRAFT.name)]);
}

function canSubmit(request: ShipmentOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ShipmentOrderStatus.DRAFT.name)]);
}

function canRevoke(request: ShipmentOrderDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, ShipmentOrderStatus.EFFECTIVE.name)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
