import { allTrue, isExisting, isStatusEqual, isStatusIn } from '@/framework/util/Checks.ts';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import MaterialReceiptStatus from '@/application/model/enums/MaterialReceiptStatus.ts';

const DRAFT_OR_CANCELED = [MaterialReceiptStatus.DRAFT, MaterialReceiptStatus.CANCELED];
const EDITABLE = [MaterialReceiptStatus.DRAFT, MaterialReceiptStatus.CANCELED, MaterialReceiptStatus.EFFECTIVE];

function canEdit(receipt: MaterialReceiptDto) {
  return allTrue([isExisting(receipt.id), isStatusIn(receipt.status, DRAFT_OR_CANCELED)]);
}

function canEditReceiveQty(receipt: MaterialReceiptDto) {
  return allTrue([isExisting(receipt.id), isStatusIn(receipt.status, EDITABLE)]);
}

function canDelete(receipt: MaterialReceiptDto) {
  return allTrue([isExisting(receipt.id), isStatusIn(receipt.status, DRAFT_OR_CANCELED)]);
}

function canSubmit(receipt: MaterialReceiptDto) {
  return allTrue([isExisting(receipt.id), isStatusIn(receipt.status, DRAFT_OR_CANCELED)]);
}

function canRevoke(receipt: MaterialReceiptDto) {
  return allTrue([isExisting(receipt.id), isStatusEqual(receipt.status, MaterialReceiptStatus.EFFECTIVE)]);
}

function canComplete(receipt: MaterialReceiptDto) {
  if (!isExisting(receipt.id)) return false;
  if (isStatusEqual(receipt.status, MaterialReceiptStatus.DRAFT) && !receipt.isOwnTransport) return true;
  if (isStatusEqual(receipt.status, MaterialReceiptStatus.EFFECTIVE) && receipt.isOwnTransport) {
    return receipt.items?.every(item => item.shipmentStatus === 'COMPLETED');
  }
  return false;
}

export default {
  canEdit,
  canEditReceiveQty,
  canDelete,
  canSubmit,
  canRevoke,
  canComplete,
};
