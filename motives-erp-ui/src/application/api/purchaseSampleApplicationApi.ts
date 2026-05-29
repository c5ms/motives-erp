import client from '@/framework/util/apiClient.ts';
import type { PurchaseSampleApplicationDto } from '@/application/model/dto/PurchaseSampleApplicationDto';
import type { PurchaseSampleDetailDto } from '@/application/model/dto/PurchaseSampleDetailDto';
import type { PurchaseSampleApplicationQuery } from '@/application/model/query/PurchaseSampleApplicationQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const purchaseSampleApplicationApi = {
  query(params: PurchaseSampleApplicationQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseSampleApplicationDto>>('purchaseSampleApplication.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<PurchaseSampleApplicationDto>('purchaseSampleApplication.getById', { id });
  },

  create(dto: PurchaseSampleApplicationDto) {
    return client.post<PurchaseSampleApplicationDto>('purchaseSampleApplication.create', dto);
  },

  save(dto: PurchaseSampleApplicationDto) {
    return client.post<PurchaseSampleApplicationDto>('purchaseSampleApplication.save', dto);
  },

  submit(id: number) {
    return client.post<PurchaseSampleApplicationDto>(`purchaseSampleApplication.submit?id=${id}`);
  },

  approve(id: number) {
    return client.post<PurchaseSampleApplicationDto>(`purchaseSampleApplication.approve?id=${id}`);
  },

  reject(id: number) {
    return client.post<PurchaseSampleApplicationDto>(`purchaseSampleApplication.reject?id=${id}`);
  },

  revoke(id: number) {
    return client.post<PurchaseSampleApplicationDto>(`purchaseSampleApplication.revoke?id=${id}`);
  },

  purchaseConfirm(id: number) {
    return client.post<PurchaseSampleApplicationDto>(`purchaseSampleApplication.purchaseConfirm?id=${id}`);
  },

  delete(id: number) {
    return client.post(`purchaseSampleApplication.delete?id=${id}`);
  },

  saveDetails(applicationId: number, details: PurchaseSampleDetailDto[]) {
    return client.post<PurchaseSampleDetailDto[]>(`purchaseSampleApplication.saveDetails?applicationId=${applicationId}`, details);
  },

  deleteDetails(applicationId: number, detailIds: number[]) {
    return client.post<void>(`purchaseSampleApplication.deleteDetails?applicationId=${applicationId}`, detailIds);
  },
};

export default purchaseSampleApplicationApi;