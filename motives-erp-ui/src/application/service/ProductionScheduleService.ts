import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto"
import CompleteStatus from "@/application/model/enums/CompleteStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(schedule: ProductionScheduleDto) {
  return isStatusEqual(schedule?.contractStatus, CompleteStatus.PENDING);
}

function canDelete(schedule: ProductionScheduleDto) {
  return allTrue([
    isExisting(schedule?.id),
    isStatusEqual(schedule?.contractStatus, CompleteStatus.PENDING)
  ]);
}

export default {
  canEdit,
  canDelete,
};
