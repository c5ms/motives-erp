import type {BizDict} from "@/application/api/bizDictApi.ts";
import {BizDictStatus} from "@/application/common/enums.ts";

export default {

  canDelete(bizDict: BizDict) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DRAFT;
  },

  canEdit(bizDict: BizDict) {
    return true;
  },

  canSubmit(bizDict: BizDict) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DRAFT;
  },

  canEnable(bizDict: BizDict) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DISABLED;
  },

  canDisable(bizDict: BizDict) {
    return !!bizDict.id && bizDict.status === BizDictStatus.ENABLED;
  },

}

