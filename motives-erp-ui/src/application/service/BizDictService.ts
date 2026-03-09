import type { BizDictDto } from "@/application/model/dto/BizDictDto"
import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(bizDict: BizDictDto) {
  return allTrue([
    isExisting(bizDict.id),
    isStatusEqual(bizDict.status, BizDictStatus.DRAFT)
  ]);
}

function canEdit(bizDict: BizDictDto) {
  return true;
}

function canSubmit(bizDict: BizDictDto) {
  return allTrue([
    isExisting(bizDict.id),
    isStatusEqual(bizDict.status, BizDictStatus.DRAFT)
  ]);
}

function canEnable(bizDict: BizDictDto) {
  return allTrue([
    isExisting(bizDict.id),
    isStatusEqual(bizDict.status, BizDictStatus.DISABLED)
  ]);
}

function canDisable(bizDict: BizDictDto) {
  return allTrue([
    isExisting(bizDict.id),
    isStatusEqual(bizDict.status, BizDictStatus.ENABLED)
  ]);
}

export default {
  canDelete,
  canEdit,
  canSubmit,
  canEnable,
  canDisable,
};
