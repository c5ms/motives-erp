import client from '@/framework/util/apiClient.ts';
import type { StyleQuery } from '@/application/model/query/StyleQuery';
import type { StyleDto } from '@/application/model/dto/StyleDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const styleApi = {
  query(params: StyleQuery, page: PageQuery) {
    return client.get<PageResult<StyleDto>>('style.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<StyleDto>(`style.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<StyleDto>>('style.search', { keyword: keyword || '' });
  },

  save(style: StyleDto) {
    return client.post<StyleDto>('style.save', style);
  },

  delete(id: number) {
    return client.post(`style.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<StyleDto>(`style.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<StyleDto>(`style.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<StyleDto>(`style.disable?id=${id}`);
  },
};

export default styleApi;
