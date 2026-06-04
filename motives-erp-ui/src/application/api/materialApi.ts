import client from '@/framework/util/apiClient.ts';
import type { MaterialQuery } from '@/application/model/query/MaterialQuery';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export interface MaterialSimilarQuery {
  supplierId?: number;
  supplierArticle?: string;
  customerArticle?: string;
  internalArticle?: string;
}

const materialApi = {
  query(params: MaterialQuery, page: PageQuery) {
    return client.get<PageResult<MaterialDto>>('material.query', { ...params, ...page });
  },

  search(keyword: string, category?: string, supplierId?: number, customerId?: number, status?: string, materialDevOrderId?: number, unboundOnly?: boolean, requireEnabledPrice?: boolean) {
    return client.get<PageResult<MaterialDto>>('material.search', { keyword: keyword || '', category, supplierId, customerId, status, materialDevOrderId, unboundOnly, requireEnabledPrice });
  },

  listSimilar(params: MaterialSimilarQuery) {
    return client.get<MaterialDto[]>('material.listSimilar', params);
  },

  getById(id: number) {
    return client.get<MaterialDto>(`material.getById?id=${id}`);
  },

  save(material: MaterialDto) {
    return client.post<MaterialDto>('material.save', material);
  },

  delete(id: number) {
    return client.post(`material.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<MaterialDto>(`material.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<MaterialDto>(`material.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<MaterialDto>(`material.disable?id=${id}`);
  },

  generateInternalArticle() {
    return client.post<string>('material.generateInternalArticle');
  },
};

export default materialApi;
