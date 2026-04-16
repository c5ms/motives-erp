import client from "@/framework/util/apiClient.ts";
import type {DingUserQuery} from "@/application/model/query/DingUserQuery";
import type {DingUserDto} from "@/application/model/dto/DingUserDto";
import type {DingUserImportResult} from "@/application/model/dto/DingUserImportResult";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

export default {
  searchUser(params: DingUserQuery) {
    return client.get<DingUserDto[]>('user.search', params);
  },

  query(params: DingUserQuery, page: PageQuery) {
    return client.get<PageResult<DingUserDto>>('user.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<DingUserDto>(`user.getById?id=${id}`);
  },

  saveUserRoles(dingUserId: number, roleIds: number[]) {
    return client.post(`user.saveUserRoles?dingUserId=${dingUserId}`, roleIds);
  },

  saveUserPurchaseRoles(dingUserId: number, purchaseRoleIds: number[]) {
    return client.post(`user.saveUserPurchaseRoles?dingUserId=${dingUserId}`, purchaseRoleIds);
  },

  syncByUserId(userId: string) {
    return client.get<DingUserDto>('user.syncByUserId', { userId });
  },

  syncByDeptId(deptId: number) {
    return client.get<DingUserDto[]>('user.syncByDeptId', { deptId });
  },

  importExcel(formData: FormData) {
    return client.post<DingUserImportResult>('user.importExcel', formData);
  },
};

