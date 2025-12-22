import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";

export default {
  canEdit(schedule: ProductionScheduleDto) {
    return !schedule?.contracted;
  },

  canDelete(schedule: ProductionScheduleDto) {
    return !!schedule?.id && !schedule?.contracted;
  },
};
