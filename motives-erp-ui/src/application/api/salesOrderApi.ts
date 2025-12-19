import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type SalesOrderQuery from "@/application/model/query/SalesOrderQuery";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto";
import type SalesOrderItemDto from "@/application/model/dto/SalesOrderItemDto";
import type SalesOrderSampleDto from "@/application/model/dto/SalesOrderSampleDto";

const salesOrderApi = {
  query(params: SalesOrderQuery, page: PageQuery) {
    return http.get<PageResult<SalesOrderDto>>("salesOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<SalesOrderDto>(`salesOrder.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<SalesOrderDto>(`salesOrder.getByNo?no=${no}`);
  },

  save(salesOrder: SalesOrderDto) {
    return http.post<SalesOrderDto>("salesOrder.save", salesOrder);
  },

  delete(id: number) {
    return http.post(`salesOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<SalesOrderDto>(`salesOrder.submit?id=${id}`);
  },

  saveItems(orderId: number, items: SalesOrderItemDto[]) {
    return http.post<SalesOrderItemDto[]>(`salesOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return http.post(`salesOrder.deleteItems?orderId=${orderId}`, itemIds);
  },

  saveSamples(orderId: number, samples: SalesOrderSampleDto[]) {
    return http.post<SalesOrderSampleDto[]>(`salesOrder.saveSamples?orderId=${orderId}`, samples);
  },

  deleteSamples(orderId: number, sampleIds: number[]) {
    return http.post(`salesOrder.deleteSamples?orderId=${orderId}`, sampleIds);
  },

  applyProductionPlan(id: number) {
    return http.post<SalesOrderDto>(`salesOrder.applyProductionPlan?id=${id}`);
  }
};

export default salesOrderApi;

