import type SupplierDto from "@/application/model/dto/SupplierDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(supplier: SupplierDto) {
  return allTrue([
    isExisting(supplier.id),
    isStatusEqual(supplier.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(supplier: SupplierDto) {
  return true;
}

function canDisable(supplier: SupplierDto) {
  return allTrue([
    isExisting(supplier.id),
    isStatusEqual(supplier.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(supplier: SupplierDto) {
  return allTrue([
    isExisting(supplier.id),
    isStatusEqual(supplier.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(supplier: SupplierDto) {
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
