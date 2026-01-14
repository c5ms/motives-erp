import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {DingUserQuery} from "@/application/model/query/DingUserQuery";
import type {DingUserDto} from "@/application/model/dto/DingUserDto";
import type {DingUserImportResult} from "@/application/model/dto/DingUserImportResult";

export  default  {
  searchUser(params: DingUserQuery) {
    return http.get<DingUserDto[]>('user.search', params)
  },

  query(params: DingUserQuery, page: PageQuery) {
    return http.get<PageResult<DingUserDto>>('user.query', {...params, ...page})
  },

  syncByUserId(userId: string) {
    return http.get<DingUserDto>('user.syncByUserId', { userId: userId })
  },

  syncByDeptId(deptId: number) {
    return http.get<DingUserDto[]>('user.syncByDeptId', { deptId: deptId })
  },

  importExcel(formData: FormData) {
    return http.post<DingUserImportResult>('user.importExcel', formData)
  },
}

