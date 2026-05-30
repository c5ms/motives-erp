import client from '@/framework/util/apiClient';
import type { DeptDto } from '@/application/model/dto/DeptDto';
import type { DeptQuery } from '@/application/model/query/DeptQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query';

const deptApi = {
  query(params: DeptQuery, page: PageQuery) {
    return client.get<PageResult<DeptDto>>('dept.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<DeptDto>(`dept.getById?id=${id}`);
  },

  save(dto: DeptDto) {
    return client.post<DeptDto>('dept.save', dto);
  },

  delete(id: number) {
    return client.post(`dept.delete?id=${id}`);
  },

  listAllActive() {
    return client.get<DeptDto[]>('dept.listAllActive');
  },
};

export default deptApi;