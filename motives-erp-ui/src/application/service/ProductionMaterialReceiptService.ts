import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";
import type ProductionMaterialReceiptDto from "@/application/model/dto/ProductionMaterialReceiptDto.ts";
import ProductionMaterialReceiptStatus from "@/application/model/enums/ProductionMaterialReceiptStatus.ts";

const DRAFT_OR_REVOKED = [ProductionMaterialReceiptStatus.DRAFT, ProductionMaterialReceiptStatus.REVOKED];

function canEdit(receipt: ProductionMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canDelete(receipt: ProductionMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canSubmit(receipt: ProductionMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusIn(receipt.status, DRAFT_OR_REVOKED)
  ]);
}

function canRevoke(receipt: ProductionMaterialReceiptDto) {
  return allTrue([
    isExisting(receipt.id),
    isStatusEqual(receipt.status, ProductionMaterialReceiptStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
