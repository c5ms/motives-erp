import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";

export default {
  canSchedule(plan: ProductionPlanDto) {
    if (!plan?.id) {
      return false;
    }
    return !plan?.scheduleCompleted;
  },
};
