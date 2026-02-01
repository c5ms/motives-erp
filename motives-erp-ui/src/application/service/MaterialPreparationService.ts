import type materialPrepOrderDto from "@/application/model/dto/MaterialPrepOrderDto.ts";
import MaterialPreparationStatus from "@/application/model/enums/MaterialPrepOrderStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(order: materialPrepOrderDto) {
  return isStatusEqual(order?.status, MaterialPreparationStatus.DRAFT);
}

function canDelete(order: materialPrepOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPreparationStatus.DRAFT)
  ]);
}

function canSubmit(order: materialPrepOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPreparationStatus.DRAFT)
  ]);
}

function canRevoke(order: materialPrepOrderDto) {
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


