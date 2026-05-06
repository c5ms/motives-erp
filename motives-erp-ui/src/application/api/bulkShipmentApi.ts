import client from '@/framework/util/apiClient.ts';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { BulkShipmentItemDto } from '@/application/model/dto/BulkShipmentItemDto';
import type { BulkShipmentQuery } from '@/application/model/query/BulkShipmentQuery';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const bulkShipmentApi = {
  save(dto: BulkCostDto) {
    return client.post<BulkCostDto>('bulkShipment.save', dto);
  },

  getById(id: number) {
    return client.get<BulkCostDto>(`bulkShipment.getById?id=${id}`);
  },

  query(query: BulkShipmentQuery, page: PageQuery) {
    return client.get<PageResult<BulkCostDto>>('bulkShipment.query', { ...query, ...page });
  },

  listAvailableSchedules() {
    return client.get<ProductionScheduleDto[]>('bulkShipment.listAvailableSchedules');
  },

  delete(id: number) {
    return client.post<void>(`bulkShipment.delete?id=${id}`);
  },

  revoke(id: number) {
    return client.post<void>(`bulkShipment.revoke?id=${id}`);
  },

  /** 提交确认（草稿→已确认） */
  submit(id: number) {
    return client.post<void>(`bulkShipment.submit?id=${id}`);
  },

  saveItems(shipmentId: number, items: BulkShipmentItemDto[]) {
    return client.post<BulkShipmentItemDto[]>(`bulkShipment.saveItems?shipmentId=${shipmentId}`, items);
  },
};

export default bulkShipmentApi;
