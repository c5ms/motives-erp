import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";

export default {
  canSchedule(plan: ProductionPlanDto) {
    return !plan?.scheduleCompleted;
  },
};
