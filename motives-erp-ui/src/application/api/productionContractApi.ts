import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ProductionContractQuery} from "@/application/model/query/ProductionContractQuery";
import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto";

const productionContractApi = {
  query(params: ProductionContractQuery, page: PageQuery) {
    return http.get<PageResult<ProductionContractDto>>('productionContract.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ProductionContractDto>(`productionContract.getById?id=${id}`)
  },

  save(dto: ProductionContractDto) {
    return http.post<ProductionContractDto>('productionContract.save', dto)
  },

  delete(id: number) {
    return http.post(`productionContract.delete?id=${id}`)
  },
};

export default productionContractApi;
