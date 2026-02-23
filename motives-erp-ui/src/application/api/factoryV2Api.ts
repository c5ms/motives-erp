import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type { FactoryV2Query } from "@/application/model/query/FactoryV2Query";
import type { FactoryV2Dto } from "@/application/model/dto/FactoryV2Dto";

const factoryV2Api = {
  query(params: FactoryV2Query, page: PageQuery) {
    return http.get<PageResult<FactoryV2Dto>>('factoryV2.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<FactoryV2Dto>(`factoryV2.getById?id=${id}`)
  },

  save(factory: FactoryV2Dto) {
    return http.post<FactoryV2Dto>('factoryV2.save', factory)
  },

  delete(id: number) {
    return http.post(`factoryV2.delete?id=${id}`)
  },

  disable(id: number) {
    return http.post<FactoryV2Dto>(`factoryV2.disable?id=${id}`)
  },

  enable(id: number) {
    return http.post<FactoryV2Dto>(`factoryV2.enable?id=${id}`)
  },

  submit(id: number) {
    return http.post<FactoryV2Dto>(`factoryV2.submit?id=${id}`)
  },

  list(params: FactoryV2Query) {
    return http.get<FactoryV2Dto[]>("factoryV2.list", params);
  }
};

export default factoryV2Api;
