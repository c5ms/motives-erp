import client from '@/framework/util/apiClient.ts';
import type { TransportOrderDto } from '@/application/model/dto/TransportOrderDto';
import type { TransportOrderQuery } from '@/application/model/query/TransportOrderQuery';
import type { TransportFeeDto } from '@/application/model/dto/TransportFeeDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const transportOrderApi = {
  query(query: TransportOrderQuery, page: PageQuery) {
    return client.get<PageResult<TransportOrderDto>>('transportOrder.query', { ...query, ...page });
  },

  search(keyword: string) {
    return client.get<TransportOrderDto[]>(`transportOrder.search?keyword=${encodeURIComponent(keyword)}`);
  },

  getById(id: number) {
    return client.get<TransportOrderDto>(`transportOrder.getById?id=${id}`);
  },

  save(dto: TransportOrderDto) {
    return client.post<TransportOrderDto>('transportOrder.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`transportOrder.delete?id=${id}`);
  },

  complete(id: number) {
    return client.post<TransportOrderDto>(`transportOrder.complete?id=${id}`);
  },

  findFees(id: number) {
    return client.get<TransportFeeDto[]>(`transportOrder.findFees?id=${id}`);
  },

  saveFees(id: number, fees: TransportFeeDto[]) {
    return client.post<TransportFeeDto[]>(`transportOrder.saveFees?id=${id}`, fees);
  },

  addFee(id: number, fee: TransportFeeDto) {
    return client.post<TransportFeeDto>(`transportOrder.addFee?id=${id}`, fee);
  },

  updateFee(id: number, feeId: number, fee: TransportFeeDto) {
    return client.post<TransportFeeDto>(`transportOrder.updateFee?id=${id}&feeId=${feeId}`, fee);
  },

  removeFee(id: number, feeId: number) {
    return client.post<void>(`transportOrder.removeFee?id=${id}&feeId=${feeId}`);
  },
};

export default transportOrderApi;