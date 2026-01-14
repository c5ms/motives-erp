import type BulkBudgetDto from "@/application/model/dto/BulkBudgetDto.ts";
import BulkBudgetStatus from "@/application/model/enums/BulkBudgetStatus.ts";

export default {

  canEdit(budget: BulkBudgetDto) {
    return !!budget?.id && budget.status === BulkBudgetStatus.DRAFT.name;
  },

  canDelete(budget: BulkBudgetDto) {
    return !!budget.id && budget.status === BulkBudgetStatus.DRAFT.name;
  },

  canSubmit(budget: BulkBudgetDto) {
    return !!budget?.id && budget?.status === BulkBudgetStatus.DRAFT.name;
  },
};

