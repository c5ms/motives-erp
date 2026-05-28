import client from '@/framework/util/apiClient.ts';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto';
import type { BulkQuotationQuery } from '@/application/model/query/BulkQuotationQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const bulkQuotationApi = {
  search(keyword?: string, customerId?: number, page?: PageQuery) {
    return client.get<PageResult<BulkQuotationDto>>('bulkQuotation.search', { keyword, customerId, ...page });
  },

  query(params: BulkQuotationQuery, page: PageQuery) {
    return client.get<PageResult<BulkQuotationDto>>('bulkQuotation.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<BulkQuotationDto>(`bulkQuotation.getById?id=${id}`);
  },

  save(dto: BulkQuotationDto, currentDeptId?: number) {
    const url = currentDeptId ? `bulkQuotation.save?currentDeptId=${currentDeptId}` : 'bulkQuotation.save';
    return client.post<BulkQuotationDto>(url, dto);
  },

  delete(id: number) {
    return client.post(`bulkQuotation.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<BulkQuotationDto>(`bulkQuotation.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<BulkQuotationDto>(`bulkQuotation.revoke?id=${id}`);
  },
};

export default bulkQuotationApi;
