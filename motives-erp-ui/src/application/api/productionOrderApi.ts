import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ProductionOrderQuery} from "@/application/model/query/ProductionOrderQuery";
import type {ProductionOrderDto} from "@/application/model/dto/ProductionOrderDto";

const productionOrderApi = {
  query(params: ProductionOrderQuery, page: PageQuery) {
    return http.get<PageResult<ProductionOrderDto>>('productionOrder.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ProductionOrderDto>(`productionOrder.getById?id=${id}`)
  },

  save(dto: ProductionOrderDto) {
    return http.post<ProductionOrderDto>('productionOrder.save', dto)
  },

  submit(id: number) {
    return http.post<ProductionOrderDto>(`productionOrder.submit?id=${id}`)
  },

  delete(id: number) {
    return http.post(`productionOrder.delete?id=${id}`)
  },
};

export default productionOrderApi;
