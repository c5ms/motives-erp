import type SalesOrderPlanDto from "@/application/model/dto/SalesOrderPlanDto.ts";
import SalesOrderPlanStatus from "@/application/model/enums/SalesOrderPlanStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/SalesOrderBudgetStatus.ts";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto.ts";

export default {

  canEdit(plan: SalesOrderPlanDto) {
    return true;
  },

  canDelete(plan: SalesOrderPlanDto) {
    return !!plan.id && plan.status === SalesOrderPlanStatus.DRAFT.name;
  },

  canSubmit(plan: SalesOrderPlanDto) {
    return !!plan?.id && plan?.status === SalesOrderPlanStatus.DRAFT.name;
  },

  canClose(plan: SalesOrderPlanDto) {
    return !!plan?.id && plan?.status === SalesOrderPlanStatus.EFFECTIVE.name;
  },

  canEditBudget(order: SalesOrderDto) {
    return order.budgetStatus !== SalesOrderBudgetStatus.COMPLETED.name
  },
};
