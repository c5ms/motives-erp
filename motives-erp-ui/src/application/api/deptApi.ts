import client from '@/framework/util/apiClient';
import type { DeptDto } from '@/application/model/dto/DeptDto';
import type { DeptUserDto } from '@/application/model/dto/DeptUserDto';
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

  list() {
    return client.get<DeptDto[]>('dept.list');
  },

  listAllActive() {
    return client.get<DeptDto[]>('dept.listAllActive');
  },

  listUsers(deptId: number) {
    return client.get<DeptUserDto[]>(`dept.listUsers?deptId=${deptId}`);
  },

  listAvailableUsers(deptId: number, keyword?: string) {
    return client.get<DeptUserDto[]>('dept.listAvailableUsers', { deptId, keyword });
  },

  addUser(deptId: number, userId: number) {
    return client.post(`dept.addUser?deptId=${deptId}&userId=${userId}`);
  },

  removeUser(deptId: number, userId: number) {
    return client.post(`dept.removeUser?deptId=${deptId}&userId=${userId}`);
  },

  setUserRoles(deptId: number, userId: number, roleIds: number[]) {
    const idsParam = roleIds.map(id => `roleIds=${id}`).join('&');
    return client.post(`dept.setUserRoles?deptId=${deptId}&userId=${userId}&${idsParam}`);
  },

  getUserRoles(deptId: number, userId: number) {
    return client.get<number[]>(`dept.getUserRoles?deptId=${deptId}&userId=${userId}`);
  },

  setUserPositions(deptId: number, userId: number, positionIds: number[]) {
    const idsParam = positionIds.map(id => `positionIds=${id}`).join('&');
    return client.post(`dept.setUserPositions?deptId=${deptId}&userId=${userId}&${idsParam}`);
  },

  getUserPositions(deptId: number, userId: number) {
    return client.get<number[]>(`dept.getUserPositions?deptId=${deptId}&userId=${userId}`);
  },
};

export default deptApi;
