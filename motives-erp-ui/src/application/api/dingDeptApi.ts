import http from "@/application/common/http.ts";
import type {DingDeptQuery} from "@/application/model/query/DingDeptQuery";
import type {DingDeptDto} from "@/application/model/dto/DingDeptDto";

export default {
  searchDept(params: DingDeptQuery) {
    return http.get<DingDeptDto[]>('dept.search', params)
  },

  list() {
    return http.get<DingDeptDto[]>('dept.list')
  },

  sync() {
    return http.post<number>('dept.sync')
  }
}

