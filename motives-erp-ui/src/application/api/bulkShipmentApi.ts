import client from '@/framework/util/apiClient.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { BulkShipmentItemDto } from '@/application/model/dto/BulkShipmentItemDto';
import type { BulkShipmentQuery } from '@/application/model/query/BulkShipmentQuery';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { UpdateBulkShipmentCommand } from '@/application/model/command/UpdateBulkShipmentCommand';

const bulkShipmentApi = {
  save(dto: BulkShipmentDto) {
    return client.post<BulkShipmentDto>('bulkShipment.save', dto);
  },

  getById(id: number) {
    return client.get<BulkShipmentDto>(`bulkShipment.getById?id=${id}`);
  },

  query(query: BulkShipmentQuery, page: PageQuery) {
    return client.get<PageResult<BulkShipmentDto>>('bulkShipment.query', { ...query, ...page });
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

  submit(id: number) {
    return client.post<void>(`bulkShipment.submit?id=${id}`);
  },

  saveItems(shipmentId: number, items: BulkShipmentItemDto[]) {
    return client.post<BulkShipmentItemDto[]>(`bulkShipment.saveItems?shipmentId=${shipmentId}`, items);
  },

  update(command: UpdateBulkShipmentCommand) {
    return client.post<BulkShipmentDto>('bulkShipment.update', command);
  },

  listAvailableForMaterialReturn() {
    return client.get<any[]>('productionMaterialReturn.listAvailableShipments');
  },
};

export default bulkShipmentApi;
