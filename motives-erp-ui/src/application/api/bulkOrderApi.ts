import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { BulkOrderQuery } from "@/application/model/query/BulkOrderQuery"
import type {BulkOrderDto, BulkOrderItemDto} from "@/application/model/dto/BulkOrderDto"

const bulkOrderApi = {
  query(params: BulkOrderQuery, page: PageQuery) {
    return http.get<PageResult<BulkOrderDto>>("bulkOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<BulkOrderDto>(`bulkOrder.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<BulkOrderDto>(`bulkOrder.getByNo?no=${no}`);
  },

  save(bulkOrder: BulkOrderDto) {
    return http.post<BulkOrderDto>("bulkOrder.save", bulkOrder);
  },

  delete(id: number) {
    return http.post(`bulkOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<BulkOrderDto>(`bulkOrder.submit?id=${id}`);
  },

  changeStyle(bulkOrderId: number, styleId: number) {
    return http.post<BulkOrderDto>("bulkOrder.changeStyle", { bulkOrderId, styleId });
  },

  saveItems(orderId: number, items: BulkOrderItemDto[]) {
    return http.post<BulkOrderItemDto[]>(`bulkOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return http.post(`bulkOrder.deleteItems?orderId=${orderId}`, itemIds);
  }
};

export default bulkOrderApi;

