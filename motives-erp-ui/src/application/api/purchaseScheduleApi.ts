import client from '@/framework/util/apiClient.ts';
import type { PurchaseScheduleQuery } from '@/application/model/query/PurchaseScheduleQuery.ts';
import type { PurchaseScheduleDto } from '@/application/model/dto/PurchaseScheduleDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const purchaseScheduleApi = {
  query(params: PurchaseScheduleQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseScheduleDto>>('purchaseSchedule.query', { ...params, ...page });
  },
  listByPlanId(planId: number) {
    return client.get<PurchaseScheduleDto[]>(`purchaseSchedule.listByPlanId?planId=${planId}`);
  },
  saveSchedule(planId: number, purchaseSchedule: PurchaseScheduleDto) {
    return client.post<PurchaseScheduleDto>(`purchaseSchedule.saveSchedule?planId=${planId}`, purchaseSchedule);
  },
  deleteSchedule(id: number) {
    return client.post(`purchaseSchedule.deleteSchedule?id=${id}`);
  },
};

export default purchaseScheduleApi;
