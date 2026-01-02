import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import SalesOrderPlanStatus from "@/application/model/enums/BulkPlanStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/BulkOrderBudgetStatus.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import {allTrue, isExisting, isStatusEqual, not} from "@/framework/util/Checks.ts";

function isClosed(plan: BulkPlanDto) {
  return isStatusEqual(plan?.status, SalesOrderPlanStatus.CLOSED);
}

function canEdit(plan: BulkPlanDto) {
  return not(isClosed(plan));
}

function canDelete(plan: BulkPlanDto) {
  return allTrue([
    not(isClosed(plan)),
    isExisting(plan.id),
    isStatusEqual(plan.status, SalesOrderPlanStatus.DRAFT)
  ]);
}

function canSubmit(plan: BulkPlanDto) {
  return allTrue([
    not(isClosed(plan)),
    isExisting(plan?.id),
    isStatusEqual(plan?.status, SalesOrderPlanStatus.DRAFT)
  ]);
}

function canClose(plan: BulkPlanDto) {
  return allTrue([
    not(isClosed(plan)),
    isExisting(plan.id),
    isStatusEqual(plan.status, SalesOrderPlanStatus.EFFECTIVE)
  ]);
}

function canReopen(plan: BulkPlanDto) {
  return allTrue([
    isClosed(plan),
    isExisting(plan.id)
  ]);
}

function canEditBudget(order: BulkOrderDto, plan?: BulkPlanDto) {
  if (plan && isClosed(plan)) {
    return false;
  }
  return not(isStatusEqual(order.budgetStatus, SalesOrderBudgetStatus.COMPLETED));
}

export default {
  isClosed,
  canEdit,
  canDelete,
  canSubmit,
  canClose,
  canReopen,
  canEditBudget,
};
