import type { VasBomDto } from "@/application/model/dto/VasBomDto"
import VasBomStatus from "@/application/model/enums/VasBomStatus.ts";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canEdit(vasBom: VasBomDto) {
  if (vasBom?.$action?.edit !== undefined) return !!vasBom.$action.edit;
  return allTrue([
    isExisting(vasBom?.id),
    isStatusEqual(vasBom?.status, VasBomStatus.DRAFT)
  ]);
}

function canDelete(vasBom: VasBomDto) {
  if (vasBom?.$action?.delete !== undefined) return !!vasBom.$action.delete;
  return allTrue([
    isExisting(vasBom?.id),
    isStatusEqual(vasBom?.status, VasBomStatus.DRAFT)
  ]);
}

function canSubmit(vasBom: VasBomDto) {
  if (vasBom?.$action?.submit !== undefined) return !!vasBom.$action.submit;
  return allTrue([
    isExisting(vasBom?.id),
    isStatusEqual(vasBom?.status, VasBomStatus.DRAFT)
  ]);
}

function canCalculateMaterialRequest(vasBom: VasBomDto) {
  return allTrue([
    isExisting(vasBom?.id),
    isStatusEqual(vasBom?.status, VasBomStatus.EFFECTIVE)
  ]);
}

function canEditItems(vasBom: VasBomDto) {
  if (vasBom?.$action?.addItem !== undefined) return !!vasBom.$action.addItem;
  return allTrue([
    isExisting(vasBom?.id),
    isStatusEqual(vasBom?.status, VasBomStatus.DRAFT)
  ]);
}

function isClosed(vasBom: VasBomDto) {
  return isStatusEqual(vasBom?.status, VasBomStatus.EFFECTIVE);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canCalculateMaterialRequest,
  canEditItems,
  isClosed,
};