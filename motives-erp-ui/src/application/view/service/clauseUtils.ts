import type {Clause} from "@/application/api/clauseApi.ts";
import {ClauseStatus} from "@/application/common/enums.ts";

export default {

  canDelete(clause: Clause) {
    return !!clause.id && clause.status === ClauseStatus.DRAFT;
  },

  canEdit(clause: Clause) {
    return true;
  },

  canSubmit(clause: Clause) {
    return !!clause.id && clause.status === ClauseStatus.DRAFT;
  },

  canEnable(clause: Clause) {
    return !!clause.id && clause.status === ClauseStatus.DISABLED;
  },

  canDisable(clause: Clause) {
    return !!clause.id && clause.status === ClauseStatus.ENABLED;
  },

}

