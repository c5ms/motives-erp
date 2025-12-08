import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type {QuotationQuery} from "@/application/model/query/QuotationQuery";
import type {QuotationDto} from "@/application/model/dto/QuotationDto";
import type {QuotationItemDto} from "@/application/model/dto/QuotationItemDto";

const quotationApi = {
  query(params: QuotationQuery, page: PageQuery) {
    return http.get<PageResult<QuotationDto>>('quotation.query', {...params, ...page})
  },

  list(params: QuotationQuery) {
    return http.get<QuotationDto[]>('quotation.list', params)
  },

  getById(id: number) {
    return http.get<QuotationDto>(`quotation.getById?id=${id}`)
  },

  save(quotation: QuotationDto) {
    return http.post<QuotationDto>('quotation.save', quotation)
  },

  delete(id: number) {
    return http.post(`quotation.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<QuotationDto>(`quotation.submit?id=${id}`)
  },

  saveItems(quotationId: number, items: QuotationItemDto[]) {
    return http.post<QuotationItemDto[]>(`quotation.saveItems?quotationId=${quotationId}`, items)
  },

  deleteItems(quotationId: number, itemIds: number[]) {
    return http.post(`quotation.deleteItems?quotationId=${quotationId}`, itemIds)
  }
};

export default quotationApi;

