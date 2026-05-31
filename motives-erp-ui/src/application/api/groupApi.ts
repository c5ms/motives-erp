import client from '@/framework/util/apiClient';
import type { GroupDto } from '@/application/model/dto/GroupDto';
import type { GroupQuery } from '@/application/model/query/GroupQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query';

const groupApi = {
  query(params: GroupQuery, page: PageQuery) {
    return client.get<PageResult<GroupDto>>('group.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<GroupDto>(`group.getById?id=${id}`);
  },

  save(dto: GroupDto) {
    return client.post<GroupDto>('group.save', dto);
  },

  delete(id: number) {
    return client.post(`group.delete?id=${id}`);
  },

  listAllActive() {
    return client.get<GroupDto[]>('group.listAllActive');
  },
};

export default groupApi;