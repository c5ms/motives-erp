import type BulkBomDto from "@/application/model/dto/BulkBomDto.ts";
import SalesOrderPlanStatus from "@/application/model/enums/BulkBomStatus.ts";
import SalesOrderBudgetStatus from "@/application/model/enums/BulkOrderBudgetStatus.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import {allTrue, isExisting, isStatusEqual, not} from "@/framework/util/Checks.ts";

function isClosed(plan: BulkBomDto) {
  return isStatusEqual(plan?.status, SalesOrderPlanStatus.CLOSED);
}

function canEdit(plan: BulkBomDto) {
  return not(isClosed(plan));
}

function canDelete(plan: BulkBomDto) {
  return allTrue([
    not(isClosed(plan)),
    isExisting(plan.id),
    isStatusEqual(plan.status, SalesOrderPlanStatus.DRAFT)
  ]);
}

function canSubmit(plan: BulkBomDto) {
  return allTrue([
    not(isClosed(plan)),
    isExisting(plan?.id),
    isStatusEqual(plan?.status, SalesOrderPlanStatus.DRAFT)
  ]);
}

function canClose(plan: BulkBomDto) {
  return allTrue([
    not(isClosed(plan)),
    isExisting(plan.id),
    isStatusEqual(plan.status, SalesOrderPlanStatus.EFFECTIVE)
  ]);
}

function canReopen(plan: BulkBomDto) {
  return allTrue([
    isClosed(plan),
    isExisting(plan.id)
  ]);
}

function canEditBudget(order: BulkOrderDto, plan?: BulkBomDto) {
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
