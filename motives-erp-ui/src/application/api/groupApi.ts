import client from '@/framework/util/apiClient';
import type { GroupDto } from '@/application/model/dto/GroupDto';
import type { GroupUserDto } from '@/application/model/dto/GroupUserDto';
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

  listUsers(groupId: number) {
    return client.get<GroupUserDto[]>(`group.listUsers?groupId=${groupId}`);
  },

  listAvailableUsers(groupId: number, keyword?: string) {
    return client.get<GroupUserDto[]>('group.listAvailableUsers', { groupId, keyword });
  },

  addUser(groupId: number, userId: number) {
    return client.post(`group.addUser?groupId=${groupId}&userId=${userId}`);
  },

  removeUser(groupId: number, userId: number) {
    return client.post(`group.removeUser?groupId=${groupId}&userId=${userId}`);
  },
};

export default groupApi;