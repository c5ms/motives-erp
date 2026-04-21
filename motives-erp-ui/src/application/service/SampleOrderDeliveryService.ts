import type { SampleOrderDeliveryDto } from '@/application/model/dto/SampleOrderDeliveryDto';
import SampleOrderDeliveryStatus from '@/application/model/enums/SampleOrderDeliveryStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canDelete(delivery: SampleOrderDeliveryDto) {
  return allTrue([isExisting(delivery?.id), isStatusEqual(delivery?.status, SampleOrderDeliveryStatus.DRAFT.name)]);
}

function canRevoke(delivery: SampleOrderDeliveryDto) {
  return allTrue([isExisting(delivery?.id), isStatusEqual(delivery?.status, SampleOrderDeliveryStatus.DELIVERED.name)]);
}

function canSubmit(delivery: SampleOrderDeliveryDto) {
  return allTrue([isExisting(delivery?.id), isStatusEqual(delivery?.status, SampleOrderDeliveryStatus.DRAFT.name)]);
}

function canEdit(delivery: SampleOrderDeliveryDto) {
  return allTrue([isExisting(delivery?.id), isStatusEqual(delivery?.status, SampleOrderDeliveryStatus.DRAFT.name)]);
}

function isEditing(delivery: SampleOrderDeliveryDto, editingDeliveryId: number | null) {
  return canEdit(delivery) && delivery.id === editingDeliveryId;
}

export default {
  canDelete,
  canRevoke,
  canSubmit,
  canEdit,
  isEditing,
};
