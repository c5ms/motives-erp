import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";
import type MaterialReceiptDto from "@/application/model/dto/MaterialReceiptDto.ts";
import MaterialReceiptStatus from "@/application/model/enums/MaterialReceiptStatus.ts";

const DRAFT_OR_REVOKED = [MaterialReceiptStatus.DRAFT, MaterialReceiptStatus.REVOKED];

function canEdit(receipt: MaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canDelete(receipt: MaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canSubmit(receipt: MaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canRevoke(receipt: MaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusEqual(receipt.status, MaterialReceiptStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
