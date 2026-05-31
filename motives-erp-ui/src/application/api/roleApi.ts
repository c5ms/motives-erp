import client from '@/framework/util/apiClient.ts';
import type { RoleDto } from '@/application/model/dto/RoleDto.ts';
import type { UserDto } from '@/application/model/dto/UserDto.ts';
import type { MenuDto } from '@/application/model/dto/MenuDto.ts';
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
  listUsersByRole(roleId: number) {
    return client.get<UserDto[]>(`role.listUsersByRole?roleId=${roleId}`);
  },
  listAvailableUsersByRole(roleId: number, keyword?: string) {
    return client.get<UserDto[]>('role.listAvailableUsersByRole', { roleId, keyword });
  },
  addUserToRole(roleId: number, userId: number) {
    return client.post(`role.addUserToRole?roleId=${roleId}&userId=${userId}`);
  },
  removeUserFromRole(roleId: number, userId: number) {
    return client.post(`role.removeUserFromRole?roleId=${roleId}&userId=${userId}`);
  },
  listMenusByRole(roleId: number) {
    return client.get<MenuDto[]>(`role.listMenusByRole?roleId=${roleId}`);
  },
  listAvailableMenusByRole(roleId: number) {
    return client.get<MenuDto[]>(`role.listAvailableMenusByRole?roleId=${roleId}`);
  },
  saveRoleMenus(roleId: number, menuIds: number[]) {
    return client.post(`role.saveRoleMenus?roleId=${roleId}`, menuIds);
  },
  addMenuToRole(roleId: number, menuId: number) {
    return client.post(`role.addMenuToRole?roleId=${roleId}&menuId=${menuId}`);
  },
  removeMenuFromRole(roleId: number, menuId: number) {
    return client.post(`role.removeMenuFromRole?roleId=${roleId}&menuId=${menuId}`);
  },
};
