import client from '@/framework/util/apiClient.ts';
import type { PurchasePositionDto } from '@/application/model/dto/PurchasePositionDto.ts';
import type { PurchasePositionQuery } from '@/application/model/query/PurchasePositionQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export default {
  list() {
    return client.get<PurchasePositionDto[]>('purchasePosition.list');
  },
  getById(id: number) {
    return client.get<PurchasePositionDto>(`purchasePosition.getById?id=${id}`);
  },
  query(params: PurchasePositionQuery, page: PageQuery) {
    return client.get<PageResult<PurchasePositionDto>>('purchasePosition.query', { ...params, ...page });
  },
  save(dto: PurchasePositionDto) {
    return client.post<PurchasePositionDto>('purchasePosition.save', dto);
  },
  enable(id: number) {
    return client.post<PurchasePositionDto>(`purchasePosition.enable?id=${id}`);
  },
  disable(id: number) {
    return client.post<PurchasePositionDto>(`purchasePosition.disable?id=${id}`);
  },
  disableWithReplacement(id: number, replacementPositionId: number) {
    return client.post<PurchasePositionDto>(`purchasePosition.disableWithReplacement?id=${id}&replacementPositionId=${replacementPositionId}`);
  },
  countMaterials(purchasePositionId: number) {
    return client.get<number>(`purchasePosition.countMaterials?purchasePositionId=${purchasePositionId}`);
  },
  delete(id: number) {
    return client.post(`purchasePosition.delete?id=${id}`);
  },
};
