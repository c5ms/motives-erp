import client from '@/framework/util/apiClient.ts';
import type { MaterialDevOrderQuery } from '@/application/model/query/MaterialDevOrderQuery';
import type { MaterialDevOrderDto } from '@/application/model/dto/MaterialDevOrderDto';
import type { MaterialDevRequirementDto } from '@/application/model/dto/MaterialDevRequirementDto';
import type { MaterialDevRecordDto } from '@/application/model/dto/MaterialDevRecordDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialDevOrderApi = {
  query(params: MaterialDevOrderQuery, page: PageQuery) {
    return client.get<PageResult<MaterialDevOrderDto>>('materialDevOrder.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialDevOrderDto>(`materialDevOrder.getById?id=${id}`);
  },

  save(dto: MaterialDevOrderDto) {
    return client.post<MaterialDevOrderDto>('materialDevOrder.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`materialDevOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<MaterialDevOrderDto>(`materialDevOrder.submit?id=${id}`);
  },

  start(id: number) {
    return client.post<MaterialDevOrderDto>(`materialDevOrder.start?id=${id}`);
  },

  complete(id: number) {
    return client.post<MaterialDevOrderDto>(`materialDevOrder.complete?id=${id}`);
  },

  saveRequirements(orderId: number, requirements: MaterialDevRequirementDto[]) {
    return client.post<MaterialDevRequirementDto[]>(`materialDevOrder.saveRequirements?orderId=${orderId}`, requirements);
  },

  deleteRequirements(orderId: number, requirementIds: number[]) {
    return client.post<void>(`materialDevOrder.deleteRequirements?orderId=${orderId}`, requirementIds);
  },

  saveRecords(orderId: number, records: MaterialDevRecordDto[]) {
    return client.post<MaterialDevRecordDto[]>(`materialDevOrder.saveRecords?orderId=${orderId}`, records);
  },

  deleteRecords(orderId: number, recordIds: number[]) {
    return client.post<void>(`materialDevOrder.deleteRecords?orderId=${orderId}`, recordIds);
  },
};

export default materialDevOrderApi;
