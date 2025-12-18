import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";

export default {
  canEdit(schedule: ProductionScheduleDto) {
    return !schedule?.id || schedule.status === ProductionScheduleStatus.DRAFT.name;
  },

  canDelete(schedule: ProductionScheduleDto) {
    return !!schedule?.id && schedule.status !== ProductionScheduleStatus.EFFECTIVE.name ;
  },

  canSubmit(schedule: ProductionScheduleDto) {
    return !!schedule?.id && schedule.status !== ProductionScheduleStatus.EFFECTIVE.name;
  },

  canCancel(schedule: ProductionScheduleDto) {
    return !!schedule?.id && schedule.status === ProductionScheduleStatus.EFFECTIVE.name;
  },
};
