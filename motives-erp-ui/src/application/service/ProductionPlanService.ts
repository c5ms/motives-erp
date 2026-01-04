import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import {allTrue, isExisting, not} from "@/framework/util/Checks.ts";

function canSchedule(plan: ProductionPlanDto) {
  return allTrue([
    isExisting(plan?.id),
    not(plan?.scheduleCompleted)
  ]);
}

export default {
  canSchedule,
};
