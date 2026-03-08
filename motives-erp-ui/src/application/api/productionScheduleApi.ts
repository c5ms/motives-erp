import client from "@/framework/util/apiClient.ts";
import type {ProductionScheduleQuery} from "@/application/model/query/ProductionScheduleQuery";
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const productionScheduleApi = {
  query(params: ProductionScheduleQuery, page: PageQuery) {
    return client.get<PageResult<ProductionScheduleDto>>('productionSchedule.query', {...params, ...page})
  },

  saveSchedule(bulkOrderId: number, schedule: ProductionScheduleDto) {
    return client.post<ProductionScheduleDto>(`productionSchedule.saveSchedule?bulkOrderId=${bulkOrderId}`, schedule);
  },

  getById(id: number) {
    return client.get<ProductionScheduleDto>(`productionSchedule.getById?id=${id}`);
  },
  updateScheduleProductionInfo(id: number, command: UpdateScheduleProductionInfoCommand) {
    return client.post<ProductionScheduleDto>(`productionSchedule.updateScheduleProductionInfo?id=${id}`, command);
  },
  cancelSchedule(id: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.cancelSchedule?id=${id}`);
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
