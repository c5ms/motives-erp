import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { ForwarderQuery } from "@/application/model/query/ForwarderQuery"
import type { ForwarderDto } from "@/application/model/dto/ForwarderDto"

const forwarderApi = {
  query(params: ForwarderQuery, page: PageQuery) {
    return http.get<PageResult<ForwarderDto>>("forwarder.query", { ...params, ...page });
  },

  search(keyword: string) {
    return http.get<PageResult<ForwarderDto>>("forwarder.search", { keyword: keyword || "" });
  },

  getById(id: number) {
    return http.get<ForwarderDto>(`forwarder.getById?id=${id}`);
  },

  save(forwarder: ForwarderDto) {
    return http.post<ForwarderDto>("forwarder.save", forwarder);
  },

  delete(id: number) {
    return http.post(`forwarder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<ForwarderDto>(`forwarder.submit?id=${id}`);
  },

  enable(id: number) {
    return http.post<ForwarderDto>(`forwarder.enable?id=${id}`);
  },

  disable(id: number) {
    return http.post<ForwarderDto>(`forwarder.disable?id=${id}`);
  },
};

export default forwarderApi;
