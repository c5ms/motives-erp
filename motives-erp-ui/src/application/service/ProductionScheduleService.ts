import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";

import ProductionScheduleContractStatus from "@/application/model/enums/ProductionScheduleContractStatus.ts";

export default {
  canEdit(schedule: ProductionScheduleDto) {
    return schedule?.contractStatus === ProductionScheduleContractStatus.PENDING.name;
  },

  canDelete(schedule: ProductionScheduleDto) {
    return !!schedule?.id && schedule?.contractStatus === ProductionScheduleContractStatus.PENDING.name;
  },
};
