import type MaterialPurchaseDto from "@/application/model/dto/MaterialPurchaseDto.ts";
import MaterialScheduleStatus from "@/application/model/enums/MaterialPurchaseStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(schedule: MaterialPurchaseDto) {
  return allTrue([
    isExisting(schedule.id),
    isStatusEqual(schedule.status, MaterialScheduleStatus.CONTRACT_PENDING.name)
  ]);
}

export default {
  canDelete,
};

