import client from '@/framework/util/apiClient.ts';
import type { ProductionScheduleQuery } from '@/application/model/query/ProductionScheduleQuery';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto';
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
    return client.get<ProductionScheduleDto[]>(`productionSchedule.listByBulkOrderId?bulkOrderId=${bulkOrderId}`);
  },

  listMaterialRequests(scheduleId: number) {
    return client.get<ProductionMaterialRequestDto[]>(`productionSchedule.listMaterialRequests?scheduleId=${scheduleId}`);
  },

  createEmptySchedule(scheduleId: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.createEmptySchedule?id=${scheduleId}`);
  },

  submit(scheduleId: number) {
    return client.post<ProductionScheduleDto>(`productionSchedule.submit?id=${scheduleId}`);
  },

  deleteSchedule(scheduleId: number) {
    return client.post<void>(`productionSchedule.deleteSchedule?id=${scheduleId}`);
  },
};

export default productionScheduleApi;
