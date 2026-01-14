import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import MaterialScheduleStatus from "@/application/model/enums/MaterialScheduleStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(schedule: MaterialScheduleDto) {
  return allTrue([
    isExisting(schedule.id),
    isStatusEqual(schedule.status, MaterialScheduleStatus.CONTRACT_PENDING.name)
  ]);
}

export default {
  canDelete,
};

