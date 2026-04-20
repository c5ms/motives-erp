import client from '@/framework/util/apiClient.ts';
import type { BulkTechnicQuery } from '@/application/model/query/BulkTechnicQuery';
import type { BulkTechnicDto } from '@/application/model/dto/BulkTechnicDto';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const technicManualApi = {
  query(params: BulkTechnicQuery, page: PageQuery) {
    return client.get<PageResult<BulkTechnicDto>>('technicManual.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<BulkTechnicDto>(`technicManual.getById?id=${id}`);
  },

  save(bulkTechnic: BulkTechnicDto) {
    return client.post<BulkTechnicDto>('technicManual.save', bulkTechnic);
  },

  delete(id: number) {
    return client.post(`technicManual.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<BulkTechnicDto>(`technicManual.submit?id=${id}`);
  },

  addOrders(technicManualId: number, orderIds: number[]) {
    return client.post<BulkTechnicDto>(`technicManual.addOrders?technicManualId=${technicManualId}`, orderIds);
  },

  removeOrders(technicManualId: number, orderIds: number[]) {
    return client.post<BulkTechnicDto>(`technicManual.removeOrders?technicManualId=${technicManualId}`, orderIds);
  },

  listAvailableOrders(technicManualId: number) {
    return client.get<BulkOrderDto[]>(`technicManual.listAvailableOrders?technicManualId=${technicManualId}`);
  },

  listBoundOrders(technicManualId: number) {
    return client.get<BulkOrderDto[]>(`technicManual.listBoundOrders?technicManualId=${technicManualId}`);
  },

  saveFiles(id: number, fileIds: number[]) {
    return client.post<BulkTechnicDto>(`technicManual.saveFiles?id=${id}`, fileIds);
  },
};

export default technicManualApi;
