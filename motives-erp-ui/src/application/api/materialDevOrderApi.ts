import client from '@/framework/util/apiClient.ts';
import type { MaterialDevOrderQuery } from '@/application/model/query/MaterialDevOrderQuery';
import type { MaterialDevOrderDto } from '@/application/model/dto/MaterialDevOrderDto';
import type { MaterialDevRequirementDto } from '@/application/model/dto/MaterialDevRequirementDto';
import type { MaterialDevDetailDto } from '@/application/model/dto/MaterialDevDetailDto';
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

  createFromBom(sampleOrderId: number, sampleBomId: number, dto: MaterialDevOrderDto) {
    return client.post<MaterialDevOrderDto>(`materialDevOrder.createFromBom?sampleOrderId=${sampleOrderId}&sampleBomId=${sampleBomId}`, dto);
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

  withdraw(id: number) {
    return client.post<MaterialDevOrderDto>(`materialDevOrder.withdraw?id=${id}`);
  },

  saveRequirements(orderId: number, requirements: MaterialDevRequirementDto[]) {
    return client.post<MaterialDevRequirementDto[]>(`materialDevOrder.saveRequirements?orderId=${orderId}`, requirements);
  },

  deleteRequirements(orderId: number, requirementIds: number[]) {
    return client.post<void>(`materialDevOrder.deleteRequirements?orderId=${orderId}`, requirementIds);
  },

  saveDetails(orderId: number, details: MaterialDevDetailDto[]) {
    return client.post<MaterialDevDetailDto[]>(`materialDevOrder.saveDetails?orderId=${orderId}`, details);
  },

  deleteDetails(orderId: number, detailIds: number[]) {
    return client.post<void>(`materialDevOrder.deleteDetails?orderId=${orderId}`, detailIds);
  },
};

export default materialDevOrderApi;
