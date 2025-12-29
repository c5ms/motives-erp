import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type BulkOrderQuery from "@/application/model/query/BulkOrderQuery.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type BulkOrderItemDto from "@/application/model/dto/BulkOrderItemDto.ts";
import type BulkOrderSampleDto from "@/application/model/dto/BulkOrderSampleDto.ts";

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

  saveItems(orderId: number, items: BulkOrderItemDto[]) {
    return http.post<BulkOrderItemDto[]>(`bulkOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return http.post(`bulkOrder.deleteItems?orderId=${orderId}`, itemIds);
  },

  saveSamples(orderId: number, samples: BulkOrderSampleDto[]) {
    return http.post<BulkOrderSampleDto[]>(`bulkOrder.saveSamples?orderId=${orderId}`, samples);
  },

  deleteSamples(orderId: number, sampleIds: number[]) {
    return http.post(`bulkOrder.deleteSamples?orderId=${orderId}`, sampleIds);
  }
};

export default bulkOrderApi;

