import type MaterialPreparationDto from "@/application/model/dto/MaterialPreparationDto.ts";
import MaterialPreparationStatus from "@/application/model/enums/MaterialPreparationStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(order: MaterialPreparationDto) {
  return isStatusEqual(order?.status, MaterialPreparationStatus.DRAFT);
}

function canDelete(order: MaterialPreparationDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPreparationStatus.DRAFT)
  ]);
}

function canSubmit(order: MaterialPreparationDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPreparationStatus.DRAFT)
  ]);
}

function canRevoke(order: MaterialPreparationDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPreparationStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke
};


