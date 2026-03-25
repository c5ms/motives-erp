import client from "@/framework/util/apiClient.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";
import type { InvoiceMatchRequestDto } from "@/application/model/dto/InvoiceMatchRequestDto.ts";

export interface InvoiceMatchRequestQuery {
  no?: string;
  supplierId?: number;
  status?: string;
}

const invoiceMatchRequestApi = {
  query(params: InvoiceMatchRequestQuery, page: PageQuery) {
    return client.get<PageResult<InvoiceMatchRequestDto>>("invoiceMatchRequest.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<InvoiceMatchRequestDto>(`invoiceMatchRequest.getById?id=${id}`);
  },

  save(dto: InvoiceMatchRequestDto) {
    return client.post<InvoiceMatchRequestDto>("invoiceMatchRequest.save", dto);
  },

  submit(id: number) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.submit?id=${id}`);
  },

  delete(id: number) {
    return client.post<void>(`invoiceMatchRequest.delete?id=${id}`);
  },
};

export default invoiceMatchRequestApi;
