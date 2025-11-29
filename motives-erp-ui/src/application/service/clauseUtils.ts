import type {ClauseDto} from "@/application/model/dto/ClauseDto.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";

export default {

  canDelete(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.DRAFT.name;
  },

  canEdit(clause: ClauseDto) {
    return true;
  },

  canSubmit(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.DRAFT.name;
  },

  canEnable(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.DISABLED.name;
  },

  canDisable(clause: ClauseDto) {
    return !!clause.id && clause.status === ClauseStatus.ENABLED.name;
  },

}

