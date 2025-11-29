import type {ClauseDto} from "@/application/model/dto/ClauseDto";
import {ClauseStatus} from "@/application/common/enums.ts";

export default {

  canDelete(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.DRAFT;
  },

  canEdit(clause: ClauseDto) {
    return true;
  },

  canSubmit(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.DRAFT;
  },

  canEnable(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.DISABLED;
  },

  canDisable(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.ENABLED;
  },

}

