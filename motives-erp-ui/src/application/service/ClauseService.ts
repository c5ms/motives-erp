import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(clause: ClauseDto) {
  return allTrue([
    isExisting(clause.id),
    isStatusEqual(clause.status, ClauseStatus.DRAFT)
  ]);
}

function canEdit(clause: ClauseDto) {
  return true;
}

function canSubmit(clause: ClauseDto) {
  return allTrue([
    isExisting(clause.id),
    isStatusEqual(clause.status, ClauseStatus.DRAFT)
  ]);
}

function canEnable(clause: ClauseDto) {
  return allTrue([
    isExisting(clause.id),
    isStatusEqual(clause.status, ClauseStatus.DISABLED)
  ]);
}

function canDisable(clause: ClauseDto) {
  return allTrue([
    isExisting(clause.id),
    isStatusEqual(clause.status, ClauseStatus.ENABLED)
  ]);
}

export default {
  canDelete,
  canEdit,
  canSubmit,
  canEnable,
  canDisable,
};
