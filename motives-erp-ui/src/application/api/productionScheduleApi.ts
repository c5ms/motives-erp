import client from "@/framework/util/apiClient.ts";
import type {ProductionScheduleQuery} from "@/application/model/query/ProductionScheduleQuery";
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const productionScheduleApi = {
  query(params: ProductionScheduleQuery, page: PageQuery) {
    return client.get<PageResult<ProductionScheduleDto>>('productionSchedule.query', {...params, ...page})
  },
  listByBulkOrderId(bulkOrderId: number) {
    return client.get<ProductionScheduleDto[]>(`productionSchedule.listByBulkOrderId?bulkOrderId=${bulkOrderId}`);
  },
  saveSchedule(bulkOrderId: number, schedule: ProductionScheduleDto) {
    return client.post<ProductionScheduleDto>(`productionSchedule.saveSchedule?bulkOrderId=${bulkOrderId}`, schedule);
  },
  deleteSchedule(id: number) {
    return client.post(`productionSchedule.deleteSchedule?id=${id}`);
  },
  getById(id: number) {
    return client.get<ProductionScheduleDto>(`productionSchedule.getById?id=${id}`);
  },
  updateScheduleProductionInfo(id: number, command: UpdateScheduleProductionInfoCommand) {
    return client.post<ProductionScheduleDto>(`productionSchedule.updateScheduleProductionInfo?id=${id}`, command);
  },
  completeProduction(id: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.completeProduction?id=${id}`);
  },
  pendingProduction(id: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.pendingProduction?id=${id}`);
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
