import type {BizDictDto} from "@/application/model/dto/BizDictDto.ts";
import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";

export default {

  canDelete(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DRAFT.name;
  },

  canEdit(bizDict: BizDictDto) {
    return true;
  },

  canSubmit(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DRAFT.name;
  },

  canEnable(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.DISABLED.name;
  },

  canDisable(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === BizDictStatus.ENABLED.name;
  },

}

