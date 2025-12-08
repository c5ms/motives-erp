import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto.ts";
import SalesOrderExecutionStatus from "@/application/model/enums/SalesOrderExecutionStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/SalesOrderBudgetStatus.ts";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto.ts";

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

  canClose(execution: SalesOrderExecutionDto) {
    return !!execution?.id && execution?.status === SalesOrderExecutionStatus.EFFECTIVE.name;
  },

  canEditBudget(editableOrders: SalesOrderDto[]) {
    return  editableOrders.length > 0 && editableOrders.some(order => order.budgetStatus !== SalesOrderBudgetStatus.EFFECTIVE.name)
  },
};

