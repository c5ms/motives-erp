import type SupplierV2Dto from "@/application/model/dto/SupplierV2Dto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(supplier: SupplierV2Dto) {
  return allTrue([
    isExisting(supplier.id),
    isStatusEqual(supplier.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(supplier: SupplierV2Dto) {
  return true;
}

function canDisable(supplier: SupplierV2Dto) {
  return allTrue([
    isExisting(supplier.id),
    isStatusEqual(supplier.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(supplier: SupplierV2Dto) {
  return allTrue([
    isExisting(supplier.id),
    isStatusEqual(supplier.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(supplier: SupplierV2Dto) {
  return allTrue([
    isExisting(supplier.id),
    isStatusEqual(supplier.status, PartnerStatus.DRAFT)
  ]);
}

export default {
  canDelete,
  canEdit,
  canDisable,
  canEnable,
  canSubmit,
};
