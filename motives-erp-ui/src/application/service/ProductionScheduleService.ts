import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import ProductionScheduleContractStatus from "@/application/model/enums/ProductionScheduleContractStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(schedule: ProductionScheduleDto) {
  return isStatusEqual(schedule?.contractStatus, ProductionScheduleContractStatus.PENDING);
}

function canDelete(schedule: ProductionScheduleDto) {
  return allTrue([
    isExisting(schedule?.id),
    isStatusEqual(schedule?.contractStatus, ProductionScheduleContractStatus.PENDING)
  ]);
}

export default {
  canEdit,
  canDelete,
};
