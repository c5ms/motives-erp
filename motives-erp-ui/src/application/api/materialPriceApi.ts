import client from '@/framework/util/apiClient.ts';
import type { MaterialPriceDto } from '@/application/model/dto/MaterialPriceDto';
import type { MaterialPriceQuery } from '@/application/model/query/MaterialPriceQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialPriceApi = {
  query(params: MaterialPriceQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPriceDto>>('materialPrice.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialPriceDto>(`materialPrice.getById?id=${id}`);
  },

  save(dto: MaterialPriceDto) {
    return client.post<MaterialPriceDto>('materialPrice.save', dto);
  },

  delete(id: number) {
    return client.post(`materialPrice.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<MaterialPriceDto>(`materialPrice.submit?id=${id}`);
  },

  approve(id: number) {
    return client.post<MaterialPriceDto>(`materialPrice.approve?id=${id}`);
  },

  reject(id: number) {
    return client.post<MaterialPriceDto>(`materialPrice.reject?id=${id}`);
  },

  resubmit(id: number) {
    return client.post<MaterialPriceDto>(`materialPrice.resubmit?id=${id}`);
  },

  enable(id: number) {
    return client.post<MaterialPriceDto>(`materialPrice.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<MaterialPriceDto>(`materialPrice.disable?id=${id}`);
  },

  listEnabledByMaterial(materialId: number, currency?: string) {
    const params: any = { materialId };
    if (currency) params.currency = currency;
    return client.get<MaterialPriceDto[]>('materialPrice.listEnabledByMaterial', params);
  },
};

export default materialPriceApi;