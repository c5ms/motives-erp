import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import IsCompleted from "@/application/model/enums/IsCompleted.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(schedule: ProductionScheduleDto) {
  return isStatusEqual(schedule?.contractStatus, IsCompleted.PENDING);
}

function canDelete(schedule: ProductionScheduleDto) {
  return allTrue([
    isExisting(schedule?.id),
    isStatusEqual(schedule?.contractStatus, IsCompleted.PENDING)
  ]);
}

export default {
  canEdit,
  canDelete,
};
