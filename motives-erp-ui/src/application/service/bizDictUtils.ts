import type {BizDictDto} from "@/application/model/dto/BizDictDto.ts";

import {BizDictStatus} from "@/application/model/enum/BizDictStatus.ts";

export default {

  canDelete(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DRAFT;
  },

  canEdit(bizDict: BizDictDto) {
    return true;
  },

  canSubmit(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DRAFT;
  },

  canEnable(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DISABLED;
  },

  canDisable(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.ENABLED;
  },

}

