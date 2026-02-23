import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";
import type { MaterialPurchaseReceiptDto } from "@/application/model/dto/MaterialPurchaseReceiptDto"
import MaterialPurchaseReceiptStatus from "@/application/model/enums/MaterialPurchaseReceiptStatus.ts";

const DRAFT_OR_CANCELED = [MaterialPurchaseReceiptStatus.DRAFT, MaterialPurchaseReceiptStatus.CANCELED];

function canEdit(receipt: MaterialPurchaseReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_CANCELED)
  ]);
}

function canDelete(receipt: MaterialPurchaseReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_CANCELED)
  ]);
}

function canSubmit(receipt: MaterialPurchaseReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_CANCELED)
  ]);
}

function canRevoke(receipt: MaterialPurchaseReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusEqual(receipt.status, MaterialPurchaseReceiptStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
