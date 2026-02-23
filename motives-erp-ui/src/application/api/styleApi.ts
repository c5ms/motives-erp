import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { StyleQuery } from "@/application/model/query/StyleQuery";
import type { StyleDto } from "@/application/model/dto/StyleDto";

const styleApi = {
  query(params: StyleQuery, page: PageQuery) {
    return http.get<PageResult<StyleDto>>("style.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<StyleDto>(`style.getById?id=${id}`);
  },

  search(keyword: string) {
    return http.get<PageResult<StyleDto>>("style.search", { keyword: keyword || "" });
  },

  save(style: StyleDto) {
    return http.post<StyleDto>("style.save", style);
  },

  delete(id: number) {
    return http.post(`style.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<StyleDto>(`style.submit?id=${id}`);
  },

  enable(id: number) {
    return http.post<StyleDto>(`style.enable?id=${id}`);
  },

  disable(id: number) {
    return http.post<StyleDto>(`style.disable?id=${id}`);
  },
};

export default styleApi;
