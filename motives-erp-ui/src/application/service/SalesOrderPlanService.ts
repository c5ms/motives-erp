import type SalesOrderPlanDto from "@/application/model/dto/SalesOrderPlanDto.ts";
import SalesOrderPlanStatus from "@/application/model/enums/SalesOrderPlanStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/SalesOrderBudgetStatus.ts";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto.ts";

export default {

  isClosed(plan: SalesOrderPlanDto) {
    return !!plan?.status && plan.status === SalesOrderPlanStatus.CLOSED.name;
  },

  canEdit(plan: SalesOrderPlanDto) {
    return !this.isClosed(plan);
  },

  canDelete(plan: SalesOrderPlanDto) {
    return !this.isClosed(plan) && !!plan.id && plan.status === SalesOrderPlanStatus.DRAFT.name;
  },

  canSubmit(plan: SalesOrderPlanDto) {
    return !this.isClosed(plan) && !!plan?.id && plan?.status === SalesOrderPlanStatus.DRAFT.name;
  },

  canClose(plan: SalesOrderPlanDto) {
    return !this.isClosed(plan) && !!plan?.id && plan?.status === SalesOrderPlanStatus.EFFECTIVE.name;
  },

  canReopen(plan: SalesOrderPlanDto) {
    return this.isClosed(plan) && !!plan?.id;
  },

  canEditBudget(order: SalesOrderDto, plan?: SalesOrderPlanDto) {
    if (plan && this.isClosed(plan)) {
      return false;
    }
    return order.budgetStatus !== SalesOrderBudgetStatus.COMPLETED.name;
  },
};
