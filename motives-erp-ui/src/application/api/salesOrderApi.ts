import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {SalesOrderQuery} from "@/application/model/query/SalesOrderQuery";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import type {SalesOrderItemDto} from "@/application/model/dto/SalesOrderItemDto";

const salesOrderApi = {
  query(params: SalesOrderQuery, page: PageQuery) {
    return http.get<PageResult<SalesOrderDto>>("salesOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<SalesOrderDto>(`salesOrder.getById?id=${id}`);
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

  batchSaveBudget(salesOrders: SalesOrderDto[]) {
    return http.post("salesOrder.batchSaveBudget", salesOrders);
  }
};

export default salesOrderApi;

