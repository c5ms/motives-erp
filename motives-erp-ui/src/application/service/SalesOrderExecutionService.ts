import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto.ts";
import SalesOrderExecutionStatus from "@/application/model/enums/SalesOrderExecutionStatus.ts";

export default {

  canEdit(execution: SalesOrderExecutionDto) {
    return true;
  },

  canDelete(execution: SalesOrderExecutionDto) {
    return !!execution.id && execution.status === SalesOrderExecutionStatus.DRAFT.name;
  },

  canSubmit(execution: SalesOrderExecutionDto) {
    return !!execution?.id && execution?.status === SalesOrderExecutionStatus.DRAFT.name;
  },
};

