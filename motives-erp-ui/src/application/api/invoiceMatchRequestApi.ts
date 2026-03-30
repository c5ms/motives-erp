import client from "@/framework/util/apiClient.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";
import type { InvoiceMatchProgressDto } from "@/application/model/dto/InvoiceMatchProgressDto.ts";
import type { InvoiceMatchRequestDto } from "@/application/model/dto/InvoiceMatchRequestDto.ts";
import type { InvoiceMatchRequestBatchAllocateCommand } from "@/application/model/command/InvoiceMatchRequestBatchAllocateCommand.ts";
import type {
  InvoiceMatchRequestItemDto,
  InvoiceMatchRequestItemInvoiceUsageDetailDto,
} from "@/application/model/dto/InvoiceMatchRequestItemDto.ts";

export interface InvoiceMatchRequestQuery {
  no?: string;
  supplierId?: number;
  status?: string;
}

const invoiceMatchRequestApi = {
  query(params: InvoiceMatchRequestQuery, page: PageQuery) {
    return client.get<PageResult<InvoiceMatchRequestDto>>(`invoiceMatchRequest.query`, { ...params, ...page });
  },

  getById(id: number) {
    return client.get<InvoiceMatchRequestDto>(`invoiceMatchRequest.getById?id=${id}`);
  },

  save(dto: { id?: number; supplierId: number }) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.save`, dto);
  },

  saveInvoices(id: number, cmd: { invoiceIds: number[] }) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.saveInvoices?id=${id}`, cmd);
  },

  removeInvoice(id: number, invoiceId: number) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.removeInvoice?id=${id}&invoiceId=${invoiceId}`, {});
  },

  saveReceiptItems(id: number, cmd: { items: InvoiceMatchRequestItemDto[] }) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.saveReceiptItems?id=${id}`, cmd);
  },

  removeReceiptItem(id: number, materialPurchaseReceiptItemId: number) {
    return client.post<InvoiceMatchRequestDto>(
      `invoiceMatchRequest.removeReceiptItem?id=${id}&materialPurchaseReceiptItemId=${materialPurchaseReceiptItemId}`,
      {},
    );
  },

  saveInvoiceReceiptAllocation(
    id: number,
    cmd: { materialPurchaseReceiptItemId: number; invoiceDetails: InvoiceMatchRequestItemInvoiceUsageDetailDto[] },
  ) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.saveInvoiceReceiptAllocation?id=${id}`, cmd);
  },

  clearInvoiceReceiptAllocation(id: number, materialPurchaseReceiptItemId: number) {
    return client.post<InvoiceMatchRequestDto>(
      `invoiceMatchRequest.clearInvoiceReceiptAllocation?id=${id}&materialPurchaseReceiptItemId=${materialPurchaseReceiptItemId}`,
      {},
    );
  },

  submit(id: number) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.revoke?id=${id}`);
  },

  batchAllocate(id: number, cmd: InvoiceMatchRequestBatchAllocateCommand) {
    return client.post<InvoiceMatchRequestDto>(`invoiceMatchRequest.batchAllocate?id=${id}`, cmd);
  },

  getMatchProgress(id: number) {
    return client.get<InvoiceMatchProgressDto>(`invoiceMatchRequest.getMatchProgress?id=${id}`);
  },

  delete(id: number) {
    return client.post<void>(`invoiceMatchRequest.delete?id=${id}`);
  },
};

export default invoiceMatchRequestApi;
