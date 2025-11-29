import type {BizDictDto} from "@/application/model/dto/BizDictDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === SysEnums.BizDictStatus.DRAFT;
  },

  canEdit(bizDict: BizDictDto) {
    return true;
  },

  canSubmit(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === SysEnums.BizDictStatus.DRAFT;
  },

  canEnable(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === SysEnums.BizDictStatus.DISABLED;
  },

  canDisable(bizDict: BizDictDto) {
    return !!bizDict.id && bizDict.status === SysEnums.BizDictStatus.ENABLED;
  },

}

