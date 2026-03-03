import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ProductionScheduleQuery} from "@/application/model/query/ProductionScheduleQuery";
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto"

const productionScheduleApi = {
  query(params: ProductionScheduleQuery, page: PageQuery) {
    return http.get<PageResult<ProductionScheduleDto>>('productionSchedule.query', {...params, ...page})
  },
  listByBulkOrderId(bulkOrderId: number) {
    return http.get<ProductionScheduleDto[]>(`productionSchedule.listByBulkOrderId?bulkOrderId=${bulkOrderId}`);
  },
  saveSchedule(bulkOrderId: number, schedule: ProductionScheduleDto) {
    return http.post<ProductionScheduleDto>(`productionSchedule.saveSchedule?bulkOrderId=${bulkOrderId}`, schedule);
  },
  deleteSchedule(id: number) {
    return http.post(`productionSchedule.deleteSchedule?id=${id}`);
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
