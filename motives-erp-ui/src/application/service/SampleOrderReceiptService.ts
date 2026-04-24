import type { SampleOrderReceiptDto } from '@/application/model/dto/SampleOrderReceiptDto';
import SampleOrderReceiptStatus from '@/application/model/enums/SampleOrderReceiptStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canDelete(receipt: SampleOrderReceiptDto) {
  return allTrue([isExisting(receipt?.id), isStatusEqual(receipt?.status, SampleOrderReceiptStatus.DRAFT.name)]);
}

function canRevoke(receipt: SampleOrderReceiptDto) {
  return allTrue([isExisting(receipt?.id), isStatusEqual(receipt?.status, SampleOrderReceiptStatus.EFFECTIVE.name)]);
}

function canSubmit(receipt: SampleOrderReceiptDto) {
  return allTrue([isExisting(receipt?.id), isStatusEqual(receipt?.status, SampleOrderReceiptStatus.DRAFT.name)]);
}

function canEdit(receipt: SampleOrderReceiptDto) {
  return allTrue([isExisting(receipt?.id), isStatusEqual(receipt?.status, SampleOrderReceiptStatus.DRAFT.name)]);
}

function isEditing(receipt: SampleOrderReceiptDto, editingReceiptId: number | null) {
  return canEdit(receipt) && receipt.id === editingReceiptId;
}

export default {
  canDelete,
  canRevoke,
  canSubmit,
  canEdit,
  isEditing,
};
