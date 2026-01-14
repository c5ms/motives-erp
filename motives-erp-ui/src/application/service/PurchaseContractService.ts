import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";
import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";

const DRAFT_OR_REVOKED_OR_REFUSE = [PurchaseContractStatus.DRAFT, PurchaseContractStatus.REVOKED, PurchaseContractStatus.REFUSE];

function canEdit(contract: PurchaseContractDto) {
  return allTrue([
    isExisting(contract?.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canDelete(contract: PurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canReview(contract: PurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canSubmit(contract: PurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED_OR_REFUSE)
  ]);
}

function canRevoke(contract: PurchaseContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusEqual(contract.status, PurchaseContractStatus.EFFECTIVE)
  ]);
}

function canRegenerateContract(contract: PurchaseContractDto) {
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
