import client from "@/framework/util/apiClient.ts";
import type { BulkOrderQuery } from "@/application/model/query/BulkOrderQuery"
import type {BulkOrderDto, BulkOrderItemDto} from "@/application/model/dto/BulkOrderDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const bulkOrderApi = {
  query(params: BulkOrderQuery, page: PageQuery) {
    return client.get<PageResult<BulkOrderDto>>("bulkOrder.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<BulkOrderDto>(`bulkOrder.getById?id=${id}`);
  },

  getByNo(no: string) {
    return client.get<BulkOrderDto>(`bulkOrder.getByNo?no=${no}`);
  },

  save(bulkOrder: BulkOrderDto) {
    return client.post<BulkOrderDto>("bulkOrder.save", bulkOrder);
  },

  delete(id: number) {
    return client.post(`bulkOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<BulkOrderDto>(`bulkOrder.submit?id=${id}`);
  },

  changeStyle(bulkOrderId: number, styleId: number) {
    return client.post<BulkOrderDto>("bulkOrder.changeStyle", { bulkOrderId, styleId });
  },

  saveItems(orderId: number, items: BulkOrderItemDto[]) {
    return client.post<BulkOrderItemDto[]>(`bulkOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return client.post(`bulkOrder.deleteItems?orderId=${orderId}`, itemIds);
  },

  queryForProduction(params: BulkOrderQuery, page: PageQuery) {
    return client.get<PageResult<BulkOrderDto>>("bulkOrder.queryForProduction", {...params, ...page});
  },

  completeSchedule(orderId: number) {
    return client.post<BulkOrderDto>(`bulkOrder.completeSchedule?orderId=${orderId}`);
  },

  pendingSchedule(orderId: number) {
    return client.post<BulkOrderDto>(`bulkOrder.pendingSchedule?orderId=${orderId}`);
  },

  completeProduction(orderId: number) {
    return client.post<BulkOrderDto>(`bulkOrder.completeProduction?orderId=${orderId}`);
  },

  pendingProduction(orderId: number) {
    return client.post<BulkOrderDto>(`bulkOrder.pendingProduction?orderId=${orderId}`);
  }
};

export default bulkOrderApi;

