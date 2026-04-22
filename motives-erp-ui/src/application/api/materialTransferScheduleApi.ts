import client from '@/framework/util/apiClient.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto';
import type { MaterialTransferScheduleQuery } from '@/application/model/query/MaterialTransferScheduleQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialTransferScheduleApi = {
  query(params: MaterialTransferScheduleQuery, page: PageQuery) {
    return client.get<PageResult<MaterialTransferScheduleDto>>('materialTransferSchedule.query', { ...params, ...page });
  },

  listByPlanId(planId: number) {
    return client.get<MaterialTransferScheduleDto[]>(`materialTransferSchedule.listByPlanId?planId=${planId}`);
  },

  saveSchedule(planId: number, schedule: MaterialTransferScheduleDto) {
    return client.post<MaterialTransferScheduleDto>(`materialTransferSchedule.saveSchedule?planId=${planId}`, schedule);
  },

  deleteSchedule(id: number) {
    return client.post(`materialTransferSchedule.deleteSchedule?id=${id}`);
  },

  queryAvailableForTransferOrder(params: MaterialTransferScheduleQuery, page: PageQuery) {
    return client.get<PageResult<MaterialTransferScheduleDto>>('materialTransferSchedule.queryAvailableForTransferOrder', { ...params, ...page });
  },

  queryAvailableProductionMaterialRequests(scheduleId: number) {
    return client.get<ProductionMaterialRequestDto[]>(`materialTransferSchedule.queryAvailableProductionMaterialRequests?scheduleId=${scheduleId}`);
  },

  queryAvailableForAllocation(scheduleId: number) {
    return client.get<ProductionMaterialRequestDto[]>(`materialTransferSchedule.queryAvailableForAllocation?scheduleId=${scheduleId}`);
  },

  updateProductionMaterialRequest(scheduleId: number, productionMaterialRequestId: number) {
    return client.post<MaterialTransferScheduleDto>(`materialTransferSchedule.updateProductionMaterialRequest?scheduleId=${scheduleId}&productionMaterialRequestId=${productionMaterialRequestId}`);
  },
};

export default materialTransferScheduleApi;
