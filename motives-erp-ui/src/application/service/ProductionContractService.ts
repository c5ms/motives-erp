import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";
import type { ProductionContractDto } from "@/application/model/dto/ProductionContractDto"

const DRAFT_OR_REVOKED = [ProductionContractStatus.DRAFT, ProductionContractStatus.REVOKED];

function canEdit(contract: ProductionContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED)
  ]);
}

function canDelete(contract: ProductionContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED)
  ]);
}

function canSubmit(contract: ProductionContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED)
  ]);
}

function canRevoke(contract: ProductionContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusEqual(contract.status, ProductionContractStatus.EFFECTIVE)
  ]);
}

function canRegenerateContract(contract: ProductionContractDto) {
  return allTrue([
    isExisting(contract.id),
    isStatusIn(contract.status, DRAFT_OR_REVOKED)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
  canRegenerateContract,
};
