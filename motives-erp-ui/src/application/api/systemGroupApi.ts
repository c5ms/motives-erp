import client from '@/framework/util/apiClient';
import type { SystemGroupDto } from '@/application/model/dto/SystemGroupDto';
import type { SystemGroupQuery } from '@/application/model/query/SystemGroupQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query';

const systemGroupApi = {
  query(params: SystemGroupQuery, page: PageQuery) {
    return client.get<PageResult<SystemGroupDto>>('systemGroup.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<SystemGroupDto>(`systemGroup.getById?id=${id}`);
  },

  save(dto: SystemGroupDto) {
    return client.post<SystemGroupDto>('systemGroup.save', dto);
  },

  delete(id: number) {
    return client.post(`systemGroup.delete?id=${id}`);
  },

  listAllActive() {
    return client.get<SystemGroupDto[]>('systemGroup.listAllActive');
  },
};

export default systemGroupApi;