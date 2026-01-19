import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type FactoryMaterialRemainderQuery from "@/application/model/query/FactoryMaterialRemainderQuery";
import type FactoryMaterialRemainderDto from "@/application/model/dto/FactoryMaterialRemainderDto.ts";

const factoryMaterialRemainderApi = {
  query(params: FactoryMaterialRemainderQuery, page: PageQuery) {
    return http.get<PageResult<FactoryMaterialRemainderDto>>('factoryMaterialRemainder.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<FactoryMaterialRemainderDto>(`factoryMaterialRemainder.getById?id=${id}`)
  },
};

export default factoryMaterialRemainderApi;
