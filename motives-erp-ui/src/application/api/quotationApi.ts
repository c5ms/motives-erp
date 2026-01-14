import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type BulkQuotationQuery from "@/application/model/query/BulkQuotationQuery.ts";
import type BulkQuotationDto from "@/application/model/dto/BulkQuotationDto.ts";
import type BulkQuotationItemDto from "@/application/model/dto/BulkQuotationItemDto.ts";

const quotationApi = {
  query(params: BulkQuotationQuery, page: PageQuery) {
    return http.get<PageResult<BulkQuotationDto>>('quotation.query', {...params, ...page})
  },

  list(params: BulkQuotationQuery) {
    return http.get<BulkQuotationDto[]>('quotation.list', params)
  },

  getById(id: number) {
    return http.get<BulkQuotationDto>(`quotation.getById?id=${id}`)
  },

  save(quotation: BulkQuotationDto) {
    return http.post<BulkQuotationDto>('quotation.save', quotation)
  },

  delete(id: number) {
    return http.post(`quotation.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<BulkQuotationDto>(`quotation.submit?id=${id}`)
  },

  saveItems(quotationId: number, items: BulkQuotationItemDto[]) {
    return http.post<BulkQuotationItemDto[]>(`quotation.saveItems?quotationId=${quotationId}`, items)
  },

  deleteItems(quotationId: number, itemIds: number[]) {
    return http.post(`quotation.deleteItems?quotationId=${quotationId}`, itemIds)
  }
};

export default quotationApi;

