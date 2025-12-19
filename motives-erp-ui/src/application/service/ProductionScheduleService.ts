import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";

export default {
  canEdit(schedule: ProductionScheduleDto) {
    return !schedule?.id
      || schedule.status === ProductionScheduleStatus.DRAFT.name
      || schedule.status === ProductionScheduleStatus.CANCELLED.name;
  },

  canDelete(schedule: ProductionScheduleDto) {
    return !!schedule?.id
      && (schedule.status === ProductionScheduleStatus.DRAFT.name || schedule.status === ProductionScheduleStatus.CANCELLED.name);
  },

  canSubmit(schedule: ProductionScheduleDto) {
    return !!schedule?.id
      && (schedule.status === ProductionScheduleStatus.DRAFT.name || schedule.status === ProductionScheduleStatus.CANCELLED.name )
      && schedule.items
      && schedule.items.length > 0;
  },

  canCancel(schedule: ProductionScheduleDto) {
    return !!schedule?.id && schedule.status === ProductionScheduleStatus.SUBMITTED.name;
  },
};
