import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";
import type FactoryMaterialReceiptDto from "@/application/model/dto/FactoryMaterialReceiptDto.ts";
import FactoryMaterialReceiptStatus from "@/application/model/enums/FactoryMaterialReceiptStatus.ts";

const DRAFT_OR_REVOKED = [FactoryMaterialReceiptStatus.DRAFT, FactoryMaterialReceiptStatus.REVOKED];

function canEdit(receipt: FactoryMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canDelete(receipt: FactoryMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canSubmit(receipt: FactoryMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canRevoke(receipt: FactoryMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusEqual(receipt.status, FactoryMaterialReceiptStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
