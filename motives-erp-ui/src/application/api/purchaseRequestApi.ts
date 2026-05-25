import client from '@/framework/util/apiClient.ts';
import type { PurchaseRequestQuery } from '@/application/model/query/PurchaseRequestQuery';
import type { PurchaseRequestDto } from '@/application/model/dto/PurchaseRequestDto';
import type { PurchaseRequestItemDto } from '@/application/model/dto/PurchaseRequestItemDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const purchaseRequestApi = {
  query(params: PurchaseRequestQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseRequestDto>>('purchaseRequest.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<PurchaseRequestDto>(`purchaseRequest.getById?id=${id}`);
  },
  getByNo(no: string) {
    return client.get<PurchaseRequestDto>(`purchaseRequest.getByNo?no=${no}`);
  },
  save(dto: PurchaseRequestDto) {
    return client.post<PurchaseRequestDto>('purchaseRequest.save', dto);
  },
  delete(id: number) {
    return client.post<void>(`purchaseRequest.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post<PurchaseRequestDto>(`purchaseRequest.submit?id=${id}`);
  },
  revoke(id: number) {
    return client.post<PurchaseRequestDto>(`purchaseRequest.revoke?id=${id}`);
  },
  saveItem(requestId: number, item: PurchaseRequestItemDto) {
    return client.post<PurchaseRequestItemDto>(`purchaseRequest.saveItem?requestId=${requestId}`, item);
  },
  deleteItem(requestId: number, itemId: number) {
    return client.post<void>(`purchaseRequest.deleteItem?requestId=${requestId}&itemId=${itemId}`);
  },
};

export default purchaseRequestApi;
