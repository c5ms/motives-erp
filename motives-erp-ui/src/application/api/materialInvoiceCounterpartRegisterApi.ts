import client from "@/framework/util/apiClient.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";
import type { MaterialInvoiceCounterpartRegisterDto } from "@/application/model/dto/MaterialInvoiceCounterpartRegisterDto.ts";
import type { AvailableShipmentDto } from "@/application/model/dto/AvailableShipmentDto.ts";
import type { MaterialInvoiceCounterpartRegisterQuery } from "@/application/model/query/MaterialInvoiceCounterpartRegisterQuery.ts";
import type { MaterialInvoiceCounterpartRegisterCommand } from "@/application/model/command/MaterialInvoiceCounterpartRegisterCommand.ts";

export interface AvailableShipmentQuery {
  companyId?: number;
  outboundFactoryId?: number;
  no?: string;
  invoiceNo?: string;
  customerId?: number;
  styleId?: number;
  shipDateStart?: string;
  shipDateEnd?: string;
  isSettled?: boolean;
  isCost?: boolean;
  materialCounterpartStatus?: string;
  garmentInvoiceStatus?: string;
}

const materialInvoiceCounterpartRegisterApi = {
  query(params: MaterialInvoiceCounterpartRegisterQuery, page: PageQuery) {
    return client.get<PageResult<MaterialInvoiceCounterpartRegisterDto>>(`materialInvoiceCounterpartRegister.query`, { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialInvoiceCounterpartRegisterDto>(`materialInvoiceCounterpartRegister.getById?id=${id}`);
  },

  save(cmd: MaterialInvoiceCounterpartRegisterCommand) {
    return client.post<MaterialInvoiceCounterpartRegisterDto>(`materialInvoiceCounterpartRegister.save`, cmd);
  },

  submit(id: number) {
    return client.post<MaterialInvoiceCounterpartRegisterDto>(`materialInvoiceCounterpartRegister.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<MaterialInvoiceCounterpartRegisterDto>(`materialInvoiceCounterpartRegister.revoke?id=${id}`);
  },

  delete(id: number) {
    return client.post<void>(`materialInvoiceCounterpartRegister.delete?id=${id}`);
  },

  validate(id: number) {
    return client.post<MaterialInvoiceCounterpartRegisterDto>(`materialInvoiceCounterpartRegister.validate?id=${id}`);
  },

  listAvailableShipments(params: AvailableShipmentQuery) {
    return client.get<AvailableShipmentDto[]>(`materialInvoiceCounterpartRegister.listAvailableShipments`, params);
  },

  saveBulkShipmentIds(id: number, bulkShipmentIds: number[]) {
    return client.post<MaterialInvoiceCounterpartRegisterDto>(`materialInvoiceCounterpartRegister.saveBulkShipmentIds?id=${id}`, bulkShipmentIds);
  },

  saveGarmentInvoiceIds(id: number, garmentInvoiceIds: number[]) {
    return client.post<MaterialInvoiceCounterpartRegisterDto>(`materialInvoiceCounterpartRegister.saveGarmentInvoiceIds?id=${id}`, garmentInvoiceIds);
  },
};

export default materialInvoiceCounterpartRegisterApi;