import { allTrue, isExisting, isStatusEqual, isStatusIn } from "@/framework/util/Checks.ts";
import type { ProductionMaterialReturnDto } from "@/application/model/dto/ProductionMaterialReturnDto.ts";
import ProductionMaterialReturnStatus from "@/application/model/enums/ProductionMaterialReturnStatus.ts";

const PENDING_OR_CANCELED = [ProductionMaterialReturnStatus.PENDING, ProductionMaterialReturnStatus.CANCELED];

function canEdit(dto: ProductionMaterialReturnDto) {
  return allTrue([
    isExisting(dto.id),
    isStatusIn(dto.status, PENDING_OR_CANCELED),
  ]);
}

function canDelete(dto: ProductionMaterialReturnDto) {
  return canEdit(dto);
}

function canSubmit(dto: ProductionMaterialReturnDto) {
  return canEdit(dto);
}

function canRevoke(dto: ProductionMaterialReturnDto) {
  return allTrue([
    isExisting(dto.id),
    isStatusEqual(dto.status, ProductionMaterialReturnStatus.COMPLETED),
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
