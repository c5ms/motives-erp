import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ProductionStockOrderQuery from "@/application/model/query/ProductionStockOrderQuery.ts";
import type ProductionStockOrderDto from "@/application/model/dto/ProductionStockOrderDto.ts";
import type UpdateProductionStockOrderMaterialActualCommand from "@/application/model/command/UpdateProductionStockOrderMaterialActualCommand.ts";

const productionStockOrderApi = {
  query(params: ProductionStockOrderQuery, page: PageQuery) {
    return http.get<PageResult<ProductionStockOrderDto>>('productionStockOrder.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ProductionStockOrderDto>(`productionStockOrder.getById?id=${id}`)
  },

  batchUpdateMaterialActual(remainId: number, commands: UpdateProductionStockOrderMaterialActualCommand[]) {
    return http.post<ProductionStockOrderDto>(`productionStockOrder.batchUpdateMaterialActual?remainId=${remainId}`, commands)
  },

  submit(remainId: number) {
    return http.post<ProductionStockOrderDto>(`productionStockOrder.submit?remainId=${remainId}`, {})
  },

  revoke(remainId: number) {
    return http.post<ProductionStockOrderDto>(`productionStockOrder.revoke?remainId=${remainId}`, {})
  },

  delete(id: number) {
    return http.post(`productionStockOrder.delete?id=${id}`)
  },
};

export default productionStockOrderApi;

