import client from '@/framework/util/apiClient.ts';
import type { FactoryQuery } from '@/application/model/query/FactoryQuery';
import type { FactoryDto } from '@/application/model/dto/FactoryDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const factoryApi = {
  query(params: FactoryQuery, page: PageQuery) {
    return client.get<PageResult<FactoryDto>>('factory.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<FactoryDto>(`factory.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<FactoryDto>>('factory.search', { keyword: keyword || '' });
  },

  save(factory: FactoryDto) {
    return client.post<FactoryDto>('factory.save', factory);
  },

  delete(id: number) {
    return client.post(`factory.delete?id=${id}`);
  },

  disable(id: number) {
    return client.post<FactoryDto>(`factory.disable?id=${id}`);
  },

  enable(id: number) {
    return client.post<FactoryDto>(`factory.enable?id=${id}`);
  },

  submit(id: number) {
    return client.post<FactoryDto>(`factory.submit?id=${id}`);
  },

  list(params: FactoryQuery) {
    return client.get<FactoryDto[]>('factory.list', params);
  },
};

export default factoryApi;
