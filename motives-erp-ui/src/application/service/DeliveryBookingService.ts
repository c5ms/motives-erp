import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto';
import DeliveryBookingStatus from '@/application/model/enums/DeliveryBookingStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(booking: DeliveryBookingDto) {
  return isStatusEqual(booking?.status, DeliveryBookingStatus.DRAFT.name);
}

function canDelete(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.DRAFT.name)]);
}

function canSubmit(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.DRAFT.name)]);
}

function canRevoke(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.EFFECTIVE.name)]);
}

function canAddRequests(booking: DeliveryBookingDto) {
  return isStatusEqual(booking?.status, DeliveryBookingStatus.DRAFT.name);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
  canAddRequests,
};
