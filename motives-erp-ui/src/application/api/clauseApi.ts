import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import http from "@/application/common/http";
import type { ClauseQuery } from "@/application/model/query/ClauseQuery";
import type { ClauseDto } from "@/application/model/dto/ClauseDto";

const clauseApi = {
  query(params: ClauseQuery, page: PageQuery) {
    return http.get<PageResult<ClauseDto>>('clause.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ClauseDto>(`clause.getById?id=${id}`)
  },

  save(clause: ClauseDto) {
    return http.post<ClauseDto>('clause.save', clause)
  },

  delete(id: number) {
    return http.post(`clause.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<ClauseDto>(`clause.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<ClauseDto>(`clause.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<ClauseDto>(`clause.disable?id=${id}`)
  }
};

export default clauseApi;

