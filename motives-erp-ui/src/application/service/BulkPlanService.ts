import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import SalesOrderPlanStatus from "@/application/model/enums/BulkPlanStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/BulkOrderBudgetStatus.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";

export default {

  isClosed(plan: BulkPlanDto) {
    return !!plan?.status && plan.status === SalesOrderPlanStatus.CLOSED.name;
  },

  canEdit(plan: BulkPlanDto) {
    return !this.isClosed(plan);
  },

  canDelete(plan: BulkPlanDto) {
    return !this.isClosed(plan) && !!plan.id && plan.status === SalesOrderPlanStatus.DRAFT.name;
  },

  canSubmit(plan: BulkPlanDto) {
    return !this.isClosed(plan) && !!plan?.id && plan?.status === SalesOrderPlanStatus.DRAFT.name;
  },

  canClose(plan: BulkPlanDto) {
    return !this.isClosed(plan) && !!plan?.id && plan?.status === SalesOrderPlanStatus.EFFECTIVE.name;
  },

  canReopen(plan: BulkPlanDto) {
    return this.isClosed(plan) && !!plan?.id;
  },

  canEditBudget(order: BulkOrderDto, plan?: BulkPlanDto) {
    if (plan && this.isClosed(plan)) {
      return false;
    }
    return order.budgetStatus !== SalesOrderBudgetStatus.COMPLETED.name;
  },
};
