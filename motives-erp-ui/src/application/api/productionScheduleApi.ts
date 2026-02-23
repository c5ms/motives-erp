import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ProductionScheduleQuery} from "@/application/model/query/ProductionScheduleQuery";
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto"

const productionScheduleApi = {
  query(params: ProductionScheduleQuery, page: PageQuery) {
    return http.get<PageResult<ProductionScheduleDto>>('productionSchedule.query', {...params, ...page})
  },
  listByPlanId(planId: number) {
    return http.get<ProductionScheduleDto[]>(`productionSchedule.listByPlanId?planId=${planId}`);
  },
  saveSchedule(planId: number, schedule: ProductionScheduleDto) {
    return http.post<ProductionScheduleDto>(`productionSchedule.saveSchedule?planId=${planId}`, schedule);
  },
  deleteSchedule(id: number) {
    return http.post(`productionSchedule.deleteSchedule?id=${id}`);
  },
  randomFill(planId: number) {
    return http.post(`dev.randomFillProductionSchedules?planId=${planId}`);
  },
  getById(id: number) {
    return http.get<ProductionScheduleDto>(`productionSchedule.getById?id=${id}`);
  },
  updateScheduleProductionInfo(id: number, command: UpdateScheduleProductionInfoCommand) {
    return http.post<ProductionScheduleDto>(`productionSchedule.updateScheduleProductionInfo?id=${id}`, command);
  },
  completeProduction(id: number) {
    return http.post<ProductionScheduleDto>(`productionSchedule.completeProduction?id=${id}`);
  },
  pendingProduction(id: number) {
    return http.post<ProductionScheduleDto>(`productionSchedule.pendingProduction?id=${id}`);
  }
};

export interface UpdateScheduleProductionInfoCommand {
  actualCuttingDate?: string;
  materialReadyDate?: string;
  materialReleaseDate?: string;
  productionStartDate?: string;
  firstWeekCapacity?: number;
  secondWeekCapacity?: number;
}

export default productionScheduleApi;
