import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type MaterialDevApplyQuery from "@/application/model/query/MaterialDevApplyQuery.ts";
import type MaterialDevApplyDto from "@/application/model/dto/MaterialDevApplyDto.ts";

const materialDevApplyApi = {
  query(params: MaterialDevApplyQuery, page: PageQuery) {
    return http.get<PageResult<MaterialDevApplyDto>>("materialDevApply.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<MaterialDevApplyDto>(`materialDevApply.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<MaterialDevApplyDto>(`materialDevApply.getByNo?no=${encodeURIComponent(no)}`);
  },

  save(dto: MaterialDevApplyDto) {
    return http.post<MaterialDevApplyDto>("materialDevApply.save", dto);
  },

  delete(id: number) {
    return http.post<void>(`materialDevApply.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<MaterialDevApplyDto>(`materialDevApply.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<MaterialDevApplyDto>(`materialDevApply.revoke?id=${id}`);
  },
};

export default materialDevApplyApi;
