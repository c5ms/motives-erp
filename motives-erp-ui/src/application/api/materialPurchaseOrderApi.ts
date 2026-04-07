import client from "@/framework/util/apiClient.ts";
import type { MaterialPurchaseOrderQuery } from "@/application/model/query/MaterialPurchaseOrderQuery"
import type { materialPurchaseOrderDto } from "@/application/model/dto/MaterialPurchaseOrderDto"
import type { MaterialPurchaseOrderItemDto } from "@/application/model/dto/MaterialPurchaseOrderItemDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const materialPurchaseOrderApi = {
  query(params: MaterialPurchaseOrderQuery, page: PageQuery) {
    return client.get<PageResult<materialPurchaseOrderDto>>("materialPurchaseOrder.query", {...params, ...page});
  },
  getById(id: number) {
    return client.get<materialPurchaseOrderDto>(`materialPurchaseOrder.getById?id=${id}`);
  },
  getByNo(no: string) {
    return client.get<materialPurchaseOrderDto>(`materialPurchaseOrder.getByNo?no=${no}`);
  },
  save(dto: materialPurchaseOrderDto) {
    return client.post<materialPurchaseOrderDto>("materialPurchaseOrder.save", dto);
  },
  delete(id: number) {
    return client.post<void>(`materialPurchaseOrder.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post<materialPurchaseOrderDto>(`materialPurchaseOrder.submit?id=${id}`);
  },
  revoke(id: number) {
    return client.post<materialPurchaseOrderDto>(`materialPurchaseOrder.revoke?id=${id}`);
  },
  saveItem(orderId: number, item: MaterialPurchaseOrderItemDto) {
    return client.post<MaterialPurchaseOrderItemDto>(`materialPurchaseOrder.saveItem?orderId=${orderId}`, item);
  },
  deleteItem(orderId: number, itemId: number) {
    return client.post<void>(`materialPurchaseOrder.deleteItem?orderId=${orderId}&itemId=${itemId}`);
  }
};

export default materialPurchaseOrderApi;
