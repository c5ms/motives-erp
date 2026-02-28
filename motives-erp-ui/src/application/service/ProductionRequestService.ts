import type { ProductionRequestDto } from "@/application/model/dto/ProductionRequestDto"
import {allTrue, isExisting, not} from "@/framework/util/Checks.ts";

function canSchedule(plan: ProductionRequestDto) {
  return allTrue([
    isExisting(plan?.id),
    not(plan?.scheduleCompleted!)
  ]);
}

export default {
  canSchedule,
};
