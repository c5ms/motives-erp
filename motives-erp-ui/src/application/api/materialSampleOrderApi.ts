import client from '@/framework/util/apiClient.ts';
import type { MaterialSampleOrderQuery } from '@/application/model/query/MaterialSampleOrderQuery';
import type { MaterialSampleOrderDto } from '@/application/model/dto/MaterialSampleOrderDto';
import type { MaterialDevRequirementDto } from '@/application/model/dto/MaterialDevRequirementDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialSampleOrderApi = {
  query(params: MaterialSampleOrderQuery, page: PageQuery) {
    return client.get<PageResult<MaterialSampleOrderDto>>('materialSampleOrder.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialSampleOrderDto>(`materialSampleOrder.getById?id=${id}`);
  },

  save(dto: MaterialSampleOrderDto) {
    return client.post<MaterialSampleOrderDto>('materialSampleOrder.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`materialSampleOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<MaterialSampleOrderDto>(`materialSampleOrder.submit?id=${id}`);
  },

  startProcess(id: number) {
    return client.post<MaterialSampleOrderDto>(`materialSampleOrder.start?id=${id}`);
  },

  completeProcess(id: number) {
    return client.post<MaterialSampleOrderDto>(`materialSampleOrder.complete?id=${id}`);
  },

  saveItems(orderId: number, items: MaterialDevRequirementDto[]) {
    return client.post<MaterialDevRequirementDto[]>(`materialSampleOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return client.post<void>(`materialSampleOrder.deleteItems?orderId=${orderId}`, itemIds);
  },
};

export default materialSampleOrderApi;
