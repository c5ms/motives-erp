import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import http from "@/application/common/http";

export interface ClauseQuery {
  name?: string;
  type?: string;
  status?: string;
}

export interface Clause {
  id?: number;
  name?: string;
  type?: string;
  content?: string;
  status?: string;
}

class ClauseApi {

  query(params: ClauseQuery, page: PageQuery) {
    return http.get<PageResult<Clause>>('clause.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<Clause>(`clause.getById?id=${id}`)
  }

  save(clause: Clause) {
    return http.post<Clause>('clause.save', clause)
  }

  delete(id: number) {
    return http.post(`clause.delete?id=${id}`)
  }

  submit(id: number) {
    return http.post<Clause>(`clause.submit?id=${id}`)
  }

  enable(id: number) {
    return http.post<Clause>(`clause.enable?id=${id}`)
  }

  disable(id: number) {
    return http.post<Clause>(`clause.disable?id=${id}`)
  }
}

export default new ClauseApi();

