import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";
import SalesOrderMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import {allTrue, anyTrue, isExisting, isNew, isStatusEqual, isStatusIn} from "@/framework/util/Checks.ts";

const DRAFT_OR_CANCELED = [SalesOrderMaterialStatus.DRAFT, SalesOrderMaterialStatus.CANCELED];

function canSubmit(material: BulkMaterialDto) {
  return allTrue([
    isExisting(material.id),
    isStatusIn(material.status, DRAFT_OR_CANCELED)
  ]);
}

function canRevoke(material: BulkMaterialDto) {
  return allTrue([
    isExisting(material.id),
    isStatusEqual(material.status, SalesOrderMaterialStatus.CONFIRMED)
  ]);
}

function canEdit(material: BulkMaterialDto) {
  return anyTrue([
    isNew(material.id),
    isStatusIn(material.status, DRAFT_OR_CANCELED)
  ]);
}

function canDelete(material: BulkMaterialDto) {
  return isStatusIn(material.status, DRAFT_OR_CANCELED);
}

export default {
  canSubmit,
  canRevoke,
  canEdit,
  canDelete,
};
