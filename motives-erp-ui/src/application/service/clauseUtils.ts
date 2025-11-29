import type {ClauseDto} from "@/application/model/dto/ClauseDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(clause: ClauseDto) {
    return !!clause.id && clause.status === SysEnums.ClauseStatus.DRAFT;
  },

  canEdit(clause: ClauseDto) {
    return true;
  },

  canSubmit(clause: ClauseDto) {
    return !!clause.id && clause.status === SysEnums.ClauseStatus.DRAFT;
  },

  canEnable(clause: ClauseDto) {
    return !!clause.id && clause.status === SysEnums.ClauseStatus.DISABLED;
  },

  canDisable(clause: ClauseDto) {
    return !!clause.id && clause.status === SysEnums.ClauseStatus.ENABLED;
  },

}

