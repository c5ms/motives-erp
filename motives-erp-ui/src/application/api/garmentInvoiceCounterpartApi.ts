import client from "@/framework/util/apiClient.ts";
import type { GarmentInvoiceCounterpartDto } from "@/application/model/dto/GarmentInvoiceCounterpartDto.ts";
import type { GarmentInvoiceCounterpartItemSaveCommand } from "@/application/model/command/GarmentInvoiceCounterpartItemSaveCommand.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const garmentInvoiceCounterpartApi = {
  query(params: { no?: string; status?: string; companyId?: number; outboundFactoryId?: number; customerId?: number; styleId?: number }, page: PageQuery) {
    return client.get<PageResult<GarmentInvoiceCounterpartDto>>("garmentInvoiceCounterpart.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<GarmentInvoiceCounterpartDto>("garmentInvoiceCounterpart.getById", { id });
  },

  create(shipmentId: number) {
    return client.post<GarmentInvoiceCounterpartDto>(`garmentInvoiceCounterpart.create?shipmentId=${shipmentId}`);
  },

  save(id: number, items: GarmentInvoiceCounterpartItemSaveCommand[]) {
    return client.post<GarmentInvoiceCounterpartDto>(`garmentInvoiceCounterpart.save?id=${id}`, items);
  },

  markAllCounterparted(id: number) {
    return client.post<GarmentInvoiceCounterpartDto>(`garmentInvoiceCounterpart.markAllCounterparted?id=${id}`);
  },

  markAllExcluded(id: number) {
    return client.post<GarmentInvoiceCounterpartDto>(`garmentInvoiceCounterpart.markAllExcluded?id=${id}`);
  },

  submit(id: number) {
    return client.post<GarmentInvoiceCounterpartDto>(`garmentInvoiceCounterpart.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<GarmentInvoiceCounterpartDto>(`garmentInvoiceCounterpart.revoke?id=${id}`);
  },

  delete(id: number) {
    return client.post(`garmentInvoiceCounterpart.delete?id=${id}`);
  }
};

export default garmentInvoiceCounterpartApi;