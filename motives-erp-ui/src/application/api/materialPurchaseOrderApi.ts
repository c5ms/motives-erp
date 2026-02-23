import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { MaterialPurchaseOrderQuery } from "@/application/model/query/MaterialPurchaseOrderQuery"
import type { materialPurchaseOrderDto } from "@/application/model/dto/MaterialPurchaseOrderDto"
import type { MaterialPurchaseOrderItemDto } from "@/application/model/dto/MaterialPurchaseOrderItemDto"

const materialPurchaseOrderApi = {
  query(params: MaterialPurchaseOrderQuery, page: PageQuery) {
    return http.get<PageResult<materialPurchaseOrderDto>>("materialPurchaseOrder.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<materialPurchaseOrderDto>(`materialPurchaseOrder.getById?id=${id}`);
  },
  getByNo(no: string) {
    return http.get<materialPurchaseOrderDto>(`materialPurchaseOrder.getByNo?no=${no}`);
  },
  save(dto: materialPurchaseOrderDto) {
    return http.post<materialPurchaseOrderDto>("materialPurchaseOrder.save", dto);
  },
  delete(id: number) {
    return http.post<void>(`materialPurchaseOrder.delete?id=${id}`);
  },
  submit(id: number) {
    return http.post<materialPurchaseOrderDto>(`materialPurchaseOrder.submit?id=${id}`);
  },
  revoke(id: number) {
    return http.post<materialPurchaseOrderDto>(`materialPurchaseOrder.revoke?id=${id}`);
  },
  saveItem(orderId: number, item: MaterialPurchaseOrderItemDto) {
    return http.post<MaterialPurchaseOrderItemDto>(`materialPurchaseOrder.saveItem?orderId=${orderId}`, item);
  },
  deleteItem(orderId: number, itemId: number) {
    return http.post<void>(`materialPurchaseOrder.deleteItem?orderId=${orderId}&itemId=${itemId}`);
  }
};

export default materialPurchaseOrderApi;
