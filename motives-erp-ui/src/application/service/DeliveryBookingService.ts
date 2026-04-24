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

function canMarkBooked(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.EFFECTIVE.name)]);
}

function canCancelBooked(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.BOOKED.name)]);
}

function canMarkCargoReady(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.BOOKED.name)]);
}

function canCancelCargoReady(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.CARGO_READY.name)]);
}

function canMarkShipped(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.CARGO_READY.name)]);
}

function canCancelShipped(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.SHIPPED.name)]);
}

function canMarkDelivered(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.SHIPPED.name)]);
}

function canCancelDelivered(booking: DeliveryBookingDto) {
  return allTrue([isExisting(booking?.id), isStatusEqual(booking?.status, DeliveryBookingStatus.DELIVERED.name)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
  canAddRequests,
  canMarkBooked,
  canCancelBooked,
  canMarkCargoReady,
  canCancelCargoReady,
  canMarkShipped,
  canCancelShipped,
  canMarkDelivered,
  canCancelDelivered,
};
