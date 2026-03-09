import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";
import type { MaterialPurchaseReturnDto } from "@/application/model/dto/MaterialPurchaseReturnDto"
import MaterialPurchaseReturnStatus from "@/application/model/enums/MaterialPurchaseReturnStatus.ts";

const DRAFT_OR_CANCELED = [MaterialPurchaseReturnStatus.DRAFT, MaterialPurchaseReturnStatus.CANCELED];

function canEdit(materialPurchaseReturn: MaterialPurchaseReturnDto) {
  return allTrue([
    isExisting(materialPurchaseReturn.id),
    isStatusIn(materialPurchaseReturn.status, DRAFT_OR_CANCELED)
  ]);
}

function canDelete(materialPurchaseReturn: MaterialPurchaseReturnDto) {
  return allTrue([
    isExisting(materialPurchaseReturn.id),
    isStatusIn(materialPurchaseReturn.status, DRAFT_OR_CANCELED)
  ]);
}

function canSubmit(materialPurchaseReturn: MaterialPurchaseReturnDto) {
  return allTrue([
    isExisting(materialPurchaseReturn.id),
    isStatusIn(materialPurchaseReturn.status, DRAFT_OR_CANCELED)
  ]);
}

function canRevoke(materialPurchaseReturn: MaterialPurchaseReturnDto) {
  return allTrue([
    isExisting(materialPurchaseReturn.id),
    isStatusEqual(materialPurchaseReturn.status, MaterialPurchaseReturnStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
