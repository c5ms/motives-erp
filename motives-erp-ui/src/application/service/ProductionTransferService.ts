import type { ProductionTransferDto } from "@/application/model/dto/ProductionTransferDto";
import ProductionTransferStatus from "@/application/model/enums/ProductionTransferStatus";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canEdit(dto: ProductionTransferDto | null | undefined) {
  return allTrue([
    isExisting(dto?.id),
    (isStatusEqual(dto?.status, ProductionTransferStatus.DRAFT.name) || isStatusEqual(dto?.status, ProductionTransferStatus.REVOKED.name)),
  ]);
}

function canSubmit(dto: ProductionTransferDto | null | undefined) {
  return allTrue([
    isExisting(dto?.id),
    (isStatusEqual(dto?.status, ProductionTransferStatus.DRAFT.name) || isStatusEqual(dto?.status, ProductionTransferStatus.REVOKED.name)),
  ]);
}

function canRevoke(dto: ProductionTransferDto | null | undefined) {
  return allTrue([isExisting(dto?.id), isStatusEqual(dto?.status, ProductionTransferStatus.EFFECTIVE.name)]);
}

function canDelete(dto: ProductionTransferDto | null | undefined) {
  return allTrue([
    isExisting(dto?.id),
    (isStatusEqual(dto?.status, ProductionTransferStatus.DRAFT.name) || isStatusEqual(dto?.status, ProductionTransferStatus.REVOKED.name)),
  ]);
}

export default {
  canEdit,
  canSubmit,
  canRevoke,
  canDelete,
};
