import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialPrepOrderQuery from "@/application/model/query/MaterialPrepOrderQuery.ts";
import type materialPrepOrderDto from "@/application/model/dto/MaterialPrepOrderDto.ts";
import type MaterialPrepOrderItemDto from "@/application/model/dto/MaterialPrepOrderItemDto.ts";

const materialPrepOrderApi = {
  query(params: MaterialPrepOrderQuery, page: PageQuery) {
    return http.get<PageResult<materialPrepOrderDto>>("materialPrepOrder.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<materialPrepOrderDto>(`materialPrepOrder.getById?id=${id}`);
  },
  getByNo(no: string) {
    return http.get<materialPrepOrderDto>(`materialPrepOrder.getByNo?no=${no}`);
  },
  save(dto: materialPrepOrderDto) {
    return http.post<materialPrepOrderDto>("materialPrepOrder.save", dto);
  },
  delete(id: number) {
    return http.post<void>(`materialPrepOrder.delete?id=${id}`);
  },
  submit(id: number) {
    return http.post<materialPrepOrderDto>(`materialPrepOrder.submit?id=${id}`);
  },
  revoke(id: number) {
    return http.post<materialPrepOrderDto>(`materialPrepOrder.revoke?id=${id}`);
  },
  saveItem(orderId: number, item: MaterialPrepOrderItemDto) {
    return http.post<MaterialPrepOrderItemDto>(`materialPrepOrder.saveItem?orderId=${orderId}`, item);
  },
  deleteItem(orderId: number, itemId: number) {
    return http.post<void>(`materialPrepOrder.deleteItem?orderId=${orderId}&itemId=${itemId}`);
  }
};

export default materialPrepOrderApi;


