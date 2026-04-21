import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { InvoiceDto } from '@/application/model/dto/InvoiceDto.ts';
import type { InvoiceQuery } from '@/application/model/query/InvoiceQuery.ts';

const invoiceApi = {
  query(params: InvoiceQuery, page: PageQuery) {
    return client.get<PageResult<InvoiceDto>>('invoice.query', { ...params, ...page });
  },

  queryForInvoiceMatchRequest(params: InvoiceQuery, page: PageQuery) {
    return client.get<PageResult<InvoiceDto>>('invoice.queryForInvoiceMatchRequest', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<InvoiceDto>(`invoice.getById?id=${id}`);
  },

  save(dto: InvoiceDto) {
    return client.post<InvoiceDto>('invoice.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`invoice.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<InvoiceDto>(`invoice.submit?id=${id}`);
  },

  cancelInvoice(id: number) {
    return client.post<InvoiceDto>(`invoice.cancelInvoice?id=${id}`);
  },

  importPdf(file: File) {
    return client.upload<InvoiceDto>('invoice.importPdf', { file }).await();
  },
};

export default invoiceApi;
