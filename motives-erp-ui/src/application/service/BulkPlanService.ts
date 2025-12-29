import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import BulkPlanStatus from "@/application/model/enums/BulkPlanStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/BulkOrderBudgetStatus.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";

export default {

  isClosed(plan: BulkPlanDto) {
    return !!plan?.status && plan.status === BulkPlanStatus.CLOSED.name;
  },

  canEdit(plan: BulkPlanDto) {
    return !this.isClosed(plan);
  },

  canDelete(plan: BulkPlanDto) {
    return !this.isClosed(plan) && !!plan.id && plan.status === BulkPlanStatus.DRAFT.name;
  },

  canSubmit(plan: BulkPlanDto) {
    return !this.isClosed(plan) && !!plan?.id && plan?.status === BulkPlanStatus.DRAFT.name;
  },

  canClose(plan: BulkPlanDto) {
    return !this.isClosed(plan) && !!plan?.id && plan?.status === BulkPlanStatus.EFFECTIVE.name;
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
