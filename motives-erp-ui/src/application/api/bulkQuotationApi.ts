import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type {BulkQuotationDto} from "@/application/model/dto/BulkQuotationDto";
import type {BulkQuotationQuery} from "@/application/model/query/BulkQuotationQuery";

const bulkQuotationApi = {
  search(keyword?: string, customerId?: number, page?: PageQuery) {
    return http.get<PageResult<BulkQuotationDto>>('bulkQuotation.search', {keyword, customerId, ...page});
  },

  query(params: BulkQuotationQuery, page: PageQuery) {
    return http.get<PageResult<BulkQuotationDto>>('bulkQuotation.query', {...params, ...page});
  },

  getById(id: number) {
    return http.get<BulkQuotationDto>(`bulkQuotation.getById?id=${id}`);
  },

  save(dto: BulkQuotationDto) {
    return http.post<BulkQuotationDto>('bulkQuotation.save', dto);
  },

  delete(id: number) {
    return http.post(`bulkQuotation.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<BulkQuotationDto>(`bulkQuotation.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<BulkQuotationDto>(`bulkQuotation.revoke?id=${id}`);
  },
};

export default bulkQuotationApi;
