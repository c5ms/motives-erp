import type { CusExpDecDto } from "@/application/model/dto/CusExpDecDto.ts";
import CusExpDecStatus from "@/application/model/enums/CusExpDecStatus.ts";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canEdit(dec: CusExpDecDto) {
  return isStatusEqual(dec?.status, CusExpDecStatus.DRAFT.name);
}

function canDelete(dec: CusExpDecDto) {
  return allTrue([isExisting(dec?.id), isStatusEqual(dec?.status, CusExpDecStatus.DRAFT.name)]);
}

function canSubmit(dec: CusExpDecDto) {
  return allTrue([isExisting(dec?.id), isStatusEqual(dec?.status, CusExpDecStatus.DRAFT.name)]);
}

function canRevoke(dec: CusExpDecDto) {
  return allTrue([isExisting(dec?.id), isStatusEqual(dec?.status, CusExpDecStatus.EFFECTIVE.name)]);
}

function canAddRequests(dec: CusExpDecDto) {
  return isStatusEqual(dec?.status, CusExpDecStatus.DRAFT.name);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
  canAddRequests,
};
