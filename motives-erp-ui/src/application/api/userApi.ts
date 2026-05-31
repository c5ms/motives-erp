import client from '@/framework/util/apiClient.ts';
import type { UserQuery } from '@/application/model/query/UserQuery';
import type { UserDto } from '@/application/model/dto/UserDto';
import type { UserImportResult } from '@/application/model/dto/UserImportResult';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export default {
  searchUser(params: UserQuery) {
    return client.get<UserDto[]>('user.search', params);
  },

  query(params: UserQuery, page: PageQuery) {
    return client.get<PageResult<UserDto>>('user.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<UserDto>(`user.getById?id=${id}`);
  },

  saveUserRoles(userId: number, roleIds: number[]) {
    return client.post(`user.saveUserRoles?userId=${userId}`, roleIds);
  },

  saveUserPurchasePositions(userId: number, positionIds: number[]) {
    return client.post(`user.saveUserPurchasePositions?userId=${userId}`, positionIds);
  },

  syncByUserId(userId: string) {
    return client.get<UserDto>('user.syncByUserId', { userId });
  },

  syncByDeptId(deptId: number) {
    return client.get<UserDto[]>('user.syncByDeptId', { deptId });
  },

  importExcel(formData: FormData) {
    return client.post<UserImportResult>('user.importExcel', formData);
  },
};
