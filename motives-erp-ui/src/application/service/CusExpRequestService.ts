import type { CusExpRequestDto } from "@/application/model/dto/CusExpRequestDto"
import CusExpRequestStatus from "@/application/model/enums/CusExpRequestStatus.ts";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canEdit(request: CusExpRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, CusExpRequestStatus.DRAFT.name)]);
}

function canDelete(request: CusExpRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, CusExpRequestStatus.DRAFT.name)]);
}

function canSubmit(request: CusExpRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, CusExpRequestStatus.DRAFT.name)]);
}

function canRevoke(request: CusExpRequestDto) {
  return allTrue([isExisting(request?.id), isStatusEqual(request?.status, CusExpRequestStatus.EFFECTIVE.name)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
