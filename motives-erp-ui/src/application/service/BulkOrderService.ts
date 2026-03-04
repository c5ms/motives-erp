import type { BulkOrderDto } from "@/application/model/dto/BulkOrderDto";
import { allTrue, isExisting, not } from "@/framework/util/Checks.ts";

function canSchedule(order: BulkOrderDto) {
  return allTrue([
    isExisting(order?.id),
    not(order?.scheduleStatus === "COMPLETED")
  ]);
}

export default {
  canSchedule,
};
