import client from '@/framework/util/apiClient.ts';
import type { RoleDto } from '@/application/model/dto/RoleDto.ts';
import type { RoleQuery } from '@/application/model/query/RoleQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export default {
  list() {
    return client.get<RoleDto[]>('role.list');
  },
  getById(id: number) {
    return client.get<RoleDto>(`role.getById?id=${id}`);
  },
  query(params: RoleQuery, page: PageQuery) {
    return client.get<PageResult<RoleDto>>('role.query', { ...params, ...page });
  },
  save(dto: RoleDto) {
    return client.post<RoleDto>('role.save', dto);
  },
  delete(id: number) {
    return client.post(`role.delete?id=${id}`);
  },
};
