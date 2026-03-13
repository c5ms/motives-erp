import type { BulkBomDto } from "@/application/model/dto/BulkBomDto"
import SalesOrderPlanStatus from "@/application/model/enums/BulkBomStatus.ts";
import CompleteStatus from "@/application/model/enums/CompleteStatus.ts";
import type { BulkOrderDto } from "@/application/model/dto/BulkOrderDto"
import {allTrue, isExisting, isStatusEqual, not} from "@/framework/util/Checks.ts";

function isClosed(plan: BulkBomDto) {
  return false;
}

function canEdit(plan: BulkBomDto) {
  return true;
}

function canDelete(plan: BulkBomDto) {
  return allTrue([
    isExisting(plan.id),
    isStatusEqual(plan.status, SalesOrderPlanStatus.DRAFT)
  ]);
}

function canSubmit(plan: BulkBomDto) {
  return allTrue([
    isExisting(plan?.id),
    isStatusEqual(plan?.status, SalesOrderPlanStatus.DRAFT)
  ]);
}

function canEditBudget(order: BulkOrderDto, plan?: BulkBomDto) {
  return not(isStatusEqual(order.budgetStatus, CompleteStatus.COMPLETED.name));
}

export default {
  isClosed,
  canEdit,
  canDelete,
  canSubmit,
  canEditBudget,
};
