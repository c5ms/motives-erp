import client from '@/framework/util/apiClient.ts';
import type { BulkOrderQuery } from '@/application/model/query/BulkOrderQuery';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import type { BulkOrderSaveCommand } from '@/application/model/command/BulkOrderSaveCommand.ts';

const bulkOrderApi = {
  query(params: BulkOrderQuery, page: PageQuery) {
    return client.get<PageResult<BulkOrderDto>>('bulkOrder.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<BulkOrderDto>(`bulkOrder.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<BulkOrderDto>>('bulkOrder.query', { no: keyword || '', page: 0, size: 20 }).then(r => r?.items ?? []);
  },

  getByNo(no: string) {
    return client.get<BulkOrderDto>(`bulkOrder.getByNo?no=${no}`);
  },

  save(data: BulkOrderDto | BulkOrderSaveCommand) {
    return client.post<BulkOrderDto>('bulkOrder.save', {
      id: data.id,
      orderDate: data.orderDate,
      styleId: data.styleId,
      styleDescription: data.styleDescription,
      po: data.po,
      poItem: data.poItem,
      unitPrice: data.unitPrice,
      deliveryDate: data.deliveryDate,
      customerRequestedFactoryDate: data.customerRequestedFactoryDate,
      customerRequestedDepartureDate: data.customerRequestedDepartureDate,
      customerRequestedArrivalDate: data.customerRequestedArrivalDate,
      deliveryAddress: data.deliveryAddress,
      customerId: data.customerId,
      quotationId: data.quotationId,
      currency: data.currency,
      sizes: data.sizes,
      color: data.color,
      incoterms: data.incoterms,
      paymentMethod: data.paymentMethod,
      mainFabric: data.mainFabric,
      mainComposition: data.mainComposition,
      takingFactoryId: data.takingFactoryId,
      remark: data.remark,
    });
  },

  delete(id: number) {
    return client.post(`bulkOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<BulkOrderDto>(`bulkOrder.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<BulkOrderDto>(`bulkOrder.revoke?id=${id}`);
  },

  changeStyle(bulkOrderId: number, styleId: number) {
    return client.post<BulkOrderDto>('bulkOrder.changeStyle', { bulkOrderId, styleId });
  },

  saveItems(orderId: number, items: BulkOrderItemDto[]) {
    return client.post<BulkOrderItemDto[]>(`bulkOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return client.post(`bulkOrder.deleteItems?orderId=${orderId}`, itemIds);
  },
};

export default bulkOrderApi;
