import client from '@/framework/util/apiClient.ts';
import type { MaterialPurchaseOrderQuery } from '@/application/model/query/MaterialPurchaseOrderQuery';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto';
import type { MaterialPurchaseOrderItemDto } from '@/application/model/dto/MaterialPurchaseOrderItemDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialPurchaseOrderApi = {
  query(params: MaterialPurchaseOrderQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseOrderDto>>('materialPurchaseOrder.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<MaterialPurchaseOrderDto>(`materialPurchaseOrder.getById?id=${id}`);
  },
  getByNo(no: string) {
    return client.get<MaterialPurchaseOrderDto>(`materialPurchaseOrder.getByNo?no=${no}`);
  },
  save(dto: MaterialPurchaseOrderDto) {
    return client.post<MaterialPurchaseOrderDto>('materialPurchaseOrder.save', dto);
  },
  delete(id: number) {
    return client.post<void>(`materialPurchaseOrder.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post<MaterialPurchaseOrderDto>(`materialPurchaseOrder.submit?id=${id}`);
  },
  revoke(id: number) {
    return client.post<MaterialPurchaseOrderDto>(`materialPurchaseOrder.revoke?id=${id}`);
  },
  saveItem(orderId: number, item: MaterialPurchaseOrderItemDto) {
    return client.post<MaterialPurchaseOrderItemDto>(`materialPurchaseOrder.saveItem?orderId=${orderId}`, item);
  },
  deleteItem(orderId: number, itemId: number) {
    return client.post<void>(`materialPurchaseOrder.deleteItem?orderId=${orderId}&itemId=${itemId}`);
  },
};

export default materialPurchaseOrderApi;
