import {allTrue, isExisting, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";
import type FactoryMaterialReturnDto from "@/application/model/dto/FactoryMaterialReturnDto.ts";
import FactoryMaterialReturnStatus from "@/application/model/enums/FactoryMaterialReturnStatus.ts";

const DRAFT_OR_REVOKED = [FactoryMaterialReturnStatus.DRAFT, FactoryMaterialReturnStatus.REVOKED];

function canEdit(returnSlip: FactoryMaterialReturnDto) {
  return allTrue([
    isExisting(returnSlip.id),
    isStatusIn(returnSlip.status, DRAFT_OR_REVOKED)
  ]);
}

function canDelete(returnSlip: FactoryMaterialReturnDto) {
  return allTrue([
    isExisting(returnSlip.id),
    isStatusIn(returnSlip.status, DRAFT_OR_REVOKED)
  ]);
}

function canSubmit(returnSlip: FactoryMaterialReturnDto) {
  return allTrue([
    isExisting(returnSlip.id),
    isStatusIn(returnSlip.status, DRAFT_OR_REVOKED)
  ]);
}

function canRevoke(returnSlip: FactoryMaterialReturnDto) {
  return allTrue([
    isExisting(returnSlip.id),
    isStatusEqual(returnSlip.status, FactoryMaterialReturnStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
