import type {ClauseDto} from "@/application/model/dto/ClauseDto.ts";

import {ClauseStatus} from "@/application/model/enum/ClauseStatus.ts";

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

