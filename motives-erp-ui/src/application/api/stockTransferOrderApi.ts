import client from '@/framework/util/apiClient.ts';
import type { StockTransferOrderDto } from '@/application/model/dto/StockTransferOrderDto.ts';
import type { StockTransferOrderQuery } from '@/application/model/query/StockTransferOrderQuery.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto.ts';
import type { StockTransferOrderConfirmCommand } from '@/application/model/command/StockTransferOrderConfirmCommand.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const stockTransferOrderApi = {
  query(params: StockTransferOrderQuery, page: PageQuery) {
    return client.get<PageResult<StockTransferOrderDto>>('stockTransferOrder.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<StockTransferOrderDto>(`stockTransferOrder.getById?id=${id}`);
  },

  save(dto: StockTransferOrderDto) {
    return client.post<StockTransferOrderDto>('stockTransferOrder.save', dto);
  },

  delete(id: number) {
    return client.post(`stockTransferOrder.delete?id=${id}`);
  },

  listSchedules(orderId: number) {
    return client.get<MaterialTransferScheduleDto[]>(`stockTransferOrder.listSchedules?orderId=${orderId}`);
  },

  queryAvailableSchedules(orderId: number) {
    return client.get<MaterialTransferScheduleDto[]>(`stockTransferOrder.queryAvailableSchedules?orderId=${orderId}`);
  },

  addItemsFromSchedules(orderId: number, scheduleIds: number[]) {
    return client.post<StockTransferOrderDto>(`stockTransferOrder.addItemsFromSchedules?orderId=${orderId}`, scheduleIds);
  },

  removeItem(orderId: number, scheduleId: number) {
    return client.post<StockTransferOrderDto>(`stockTransferOrder.removeItem?orderId=${orderId}&scheduleId=${scheduleId}`);
  },

  confirm(orderId: number, command?: StockTransferOrderConfirmCommand) {
    return client.post<StockTransferOrderDto>('stockTransferOrder.confirm?orderId=' + orderId, command ?? {});
  },

  revoke(orderId: number) {
    return client.post<StockTransferOrderDto>(`stockTransferOrder.revoke?orderId=${orderId}`);
  },
};

export default stockTransferOrderApi;
