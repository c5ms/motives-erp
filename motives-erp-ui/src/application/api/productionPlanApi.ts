import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ProductionPlanQuery from "@/application/model/query/ProductionPlanQuery";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto";

const productionPlanApi = {
  getById(id: number) {
    return http.get<ProductionPlanDto>(`productionPlan.getById?id=${id}`);
  },
  query(params: ProductionPlanQuery, page: PageQuery) {
    return http.get<PageResult<ProductionPlanDto>>("productionPlan.query", {...params, ...page});
  },
  saveSchedule(planId: number, schedule: ProductionScheduleDto) {
    return http.post<ProductionScheduleDto>(`productionPlan.saveSchedule?planId=${planId}`, schedule);
  },
  deleteSchedule(id: number) {
    return http.post(`productionPlan.deleteSchedule?id=${id}`);
  },
  submitSchedule(id: number) {
    return http.post<ProductionScheduleDto>(`productionPlan.submitSchedule?id=${id}`);
  },
  cancelSchedule(id: number) {
    return http.post<ProductionScheduleDto>(`productionPlan.cancelSchedule?id=${id}`);
  },
  completeSchedule(planId: number) {
    return http.post<ProductionPlanDto>(`productionPlan.completeSchedule?planId=${planId}`);
  },
  unCompleteSchedule(planId: number) {
    return http.post<ProductionPlanDto>(`productionPlan.unCompleteSchedule?planId=${planId}`);
  },
  completeProduction(planId: number) {
    return http.post<ProductionPlanDto>(`productionPlan.completeProduction?planId=${planId}`);
  },
  unCompleteProduction(planId: number) {
    return http.post<ProductionPlanDto>(`productionPlan.unCompleteProduction?planId=${planId}`);
  }
};

export default productionPlanApi;
