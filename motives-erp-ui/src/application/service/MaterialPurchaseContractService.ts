import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import PurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";

const DRAFT_OR_REVOKED_OR_REFUSE = [PurchaseContractStatus.DRAFT, PurchaseContractStatus.REVOKED, PurchaseContractStatus.REFUSE];

function canEdit(contract: MaterialPurchaseContractDto) {
  return allTrue([
    isExisting(contract?.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canDelete(contract: MaterialPurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canReview(contract: MaterialPurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canSubmit(contract: MaterialPurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canRevoke(contract: MaterialPurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusEqual(contract.status, PurchaseContractStatus.EFFECTIVE)
  ]);
}

function canRegenerateContract(contract: MaterialPurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canReview,
  canSubmit,
  canRevoke,
  canRegenerateContract,
};
