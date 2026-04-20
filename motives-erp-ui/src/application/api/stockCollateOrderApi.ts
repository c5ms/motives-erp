import client from '@/framework/util/apiClient.ts';
import type { StockCollateOrderDto } from '@/application/model/dto/StockCollateOrderDto';
import type { StockCollateOrderQuery } from '@/application/model/query/StockCollateOrderQuery';
import type { StockCollateOrderSaveItemDto } from '@/application/model/dto/StockCollateOrderSaveItemDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const stockCollateOrderApi = {
  query(params: StockCollateOrderQuery, page: PageQuery) {
    return client.get<PageResult<StockCollateOrderDto>>('stockCollateOrder.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<StockCollateOrderDto>(`stockCollateOrder.getById?id=${id}`);
  },

  save(order: StockCollateOrderDto) {
    return client.post<StockCollateOrderDto>('stockCollateOrder.save', order);
  },

  delete(id: number) {
    return client.post(`stockCollateOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<StockCollateOrderDto>(`stockCollateOrder.submit?id=${id}`);
  },

  completed(id: number) {
    return client.post<StockCollateOrderDto>(`stockCollateOrder.completed?id=${id}`);
  },

  saveItems(orderId: number, body: StockCollateOrderSaveItemDto[]) {
    return client.post(`stockCollateOrder.saveItems?orderId=${orderId}`, body);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return client.post(`stockCollateOrder.deleteItems?orderId=${orderId}`, itemIds);
  },
};

export default stockCollateOrderApi;
