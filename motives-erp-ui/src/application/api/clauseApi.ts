import client from '@/framework/util/apiClient.ts';
import type { ClauseQuery } from '@/application/model/query/ClauseQuery';
import type { ClauseDto } from '@/application/model/dto/ClauseDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const clauseApi = {
  query(params: ClauseQuery, page: PageQuery) {
    return client.get<PageResult<ClauseDto>>('clause.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<ClauseDto>(`clause.getById?id=${id}`);
  },

  save(clause: ClauseDto) {
    return client.post<ClauseDto>('clause.save', clause);
  },

  delete(id: number) {
    return client.post(`clause.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<ClauseDto>(`clause.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<ClauseDto>(`clause.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<ClauseDto>(`clause.disable?id=${id}`);
  },
};

export default clauseApi;
