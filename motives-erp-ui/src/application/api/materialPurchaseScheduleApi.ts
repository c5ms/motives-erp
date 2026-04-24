import client from '@/framework/util/apiClient.ts';
import type { MaterialPurchaseScheduleQuery } from '@/application/model/query/MaterialPurchaseScheduleQuery.ts';
import type { MaterialPurchaseScheduleDto } from '@/application/model/dto/MaterialPurchaseScheduleDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialPurchaseScheduleApi = {
  query(params: MaterialPurchaseScheduleQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseScheduleDto>>('materialPurchaseSchedule.query', { ...params, ...page });
  },
  listByPlanId(planId: number) {
    return client.get<MaterialPurchaseScheduleDto[]>(`materialPurchaseSchedule.listByPlanId?planId=${planId}`);
  },
  saveSchedule(planId: number, purchaseSchedule: MaterialPurchaseScheduleDto) {
    return client.post<MaterialPurchaseScheduleDto>(`materialPurchaseSchedule.saveSchedule?planId=${planId}`, purchaseSchedule);
  },
  deleteSchedule(id: number) {
    return client.post(`materialPurchaseSchedule.deleteSchedule?id=${id}`);
  },
};

export default materialPurchaseScheduleApi;
