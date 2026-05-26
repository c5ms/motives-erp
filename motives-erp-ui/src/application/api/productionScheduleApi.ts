import client from '@/framework/util/apiClient.ts';
import type { ProductionScheduleQuery } from '@/application/model/query/ProductionScheduleQuery';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { UpdateScheduleProductionInfoCommand } from '@/application/model/command/UpdateScheduleProductionInfoCommand.ts';

const productionScheduleApi = {
  query(params: ProductionScheduleQuery, page: PageQuery) {
    return client.get<PageResult<ProductionScheduleDto>>('productionSchedule.query', { ...params, ...page });
  },

  saveSchedule(dto: ProductionScheduleDto) {
    return client.post<ProductionScheduleDto>('productionSchedule.saveSchedule', dto);
  },

  getById(id: number) {
    return client.get<ProductionScheduleDto>(`productionSchedule.getById?id=${id}`);
  },
  updateScheduleProductionInfo(id: number, command: UpdateScheduleProductionInfoCommand) {
    return client.post<ProductionScheduleDto>(`productionSchedule.updateScheduleProductionInfo?id=${id}`, command);
  },
  cancelSchedule(id: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.cancelSchedule?id=${id}`);
  },

  listByBulkOrderId(bulkOrderId: number) {
    return client.get<ProductionScheduleDto | null>(`productionSchedule.listByBulkOrderId?bulkOrderId=${bulkOrderId}`);
  },

  listMaterialRequests(scheduleId: number) {
    return client.get<MaterialRequestDto[]>(`productionSchedule.listMaterialRequests?scheduleId=${scheduleId}`);
  },

  submit(scheduleId: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.submit?id=${scheduleId}`);
  },
};

export default productionScheduleApi;
