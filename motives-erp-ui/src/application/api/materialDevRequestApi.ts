import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type MaterialDevRequestQuery from "@/application/model/query/MaterialDevRequestQuery.ts";
import type MaterialDevRequestDto from "@/application/model/dto/MaterialDevRequestDto.ts";

const materialDevRequestApi = {
  query(params: MaterialDevRequestQuery, page: PageQuery) {
    return http.get<PageResult<MaterialDevRequestDto>>("materialDevRequest.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<MaterialDevRequestDto>(`materialDevRequest.getById?id=${id}`);
  },

  startDevelop(id: number) {
    return http.post<MaterialDevRequestDto>(`materialDevRequest.startDevelop?id=${id}`);
  },

  cancelDevelop(id: number) {
    return http.post<MaterialDevRequestDto>(`materialDevRequest.cancelDevelop?id=${id}`);
  },

  complete(id: number, completedMaterialId: number) {
    return http.post<MaterialDevRequestDto>(`materialDevRequest.complete?id=${id}&completedMaterialId=${completedMaterialId}`);
  },

  revoke(id: number) {
    return http.post<MaterialDevRequestDto>(`materialDevRequest.revoke?id=${id}`);
  },
};

export default materialDevRequestApi;
