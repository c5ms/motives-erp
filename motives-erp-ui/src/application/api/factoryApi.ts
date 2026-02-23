import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type { FactoryQuery } from "@/application/model/query/FactoryQuery";
import type { FactoryDto } from "@/application/model/dto/FactoryDto";

const factoryApi = {
  query(params: FactoryQuery, page: PageQuery) {
    return http.get<PageResult<FactoryDto>>('factory.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<FactoryDto>(`factory.getById?id=${id}`)
  },

  search(keyword: string) {
    return http.get<PageResult<FactoryDto>>('factory.search', { keyword: keyword || '' })
  },

  save(factory: FactoryDto) {
    return http.post<FactoryDto>('factory.save', factory)
  },

  delete(id: number) {
    return http.post(`factory.delete?id=${id}`)
  },

  disable(id: number) {
    return http.post<FactoryDto>(`factory.disable?id=${id}`)
  },

  enable(id: number) {
    return http.post<FactoryDto>(`factory.enable?id=${id}`)
  },

  submit(id: number) {
    return http.post<FactoryDto>(`factory.submit?id=${id}`)
  },

  list(params: FactoryQuery) {
    return http.get<FactoryDto[]>("factory.list", params);
  }
};

export default factoryApi;

