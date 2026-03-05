import client from "@/framework/util/apiClient.ts";
import type { CusExpDecDto } from "@/application/model/dto/CusExpDecDto.ts";
import type { CusExpDecFeeDto } from "@/application/model/dto/CusExpDecFeeDto.ts";
import type { CusExpDecQuery } from "@/application/model/query/CusExpDecQuery.ts";
import type { CusExpRequestDto } from "@/application/model/dto/CusExpRequestDto.ts";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const cusExpDecApi = {
  query(params: CusExpDecQuery, page: PageQuery) {
    return client.get<PageResult<CusExpDecDto>>("cusExpDec.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<CusExpDecDto>(`cusExpDec.getById?id=${id}`);
  },

  create(companyId?: number) {
    const url = companyId != null ? `cusExpDec.create?companyId=${companyId}` : "cusExpDec.create";
    return client.post<CusExpDecDto>(url, {});
  },

  save(dto: CusExpDecDto) {
    return client.post<CusExpDecDto>("cusExpDec.save", dto);
  },

  delete(id: number) {
    return client.post(`cusExpDec.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<CusExpDecDto>(`cusExpDec.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<CusExpDecDto>(`cusExpDec.revoke?id=${id}`);
  },

  updateFees(decId: number, fees: CusExpDecFeeDto[]) {
    return client.post<CusExpDecDto>(`cusExpDec.updateFees?decId=${decId}`, fees);
  },

  addCusExpRequests(decId: number, requestIds: number[]) {
    return client.post<CusExpDecDto>(`cusExpDec.addCusExpRequests?decId=${decId}`, requestIds);
  },

  removeCusExpRequests(decId: number, requestIds: number[]) {
    return client.post<CusExpDecDto>(`cusExpDec.removeCusExpRequests?decId=${decId}`, requestIds);
  },

  listBoundCusExpRequests(decId: number) {
    return client.get<CusExpRequestDto[]>(`cusExpDec.listBoundCusExpRequests?decId=${decId}`);
  },

  listAvailableCusExpRequests(decId: number) {
    return client.get<CusExpRequestDto[]>(`cusExpDec.listAvailableCusExpRequests?decId=${decId}`);
  },

  listBulkShipments(decId: number) {
    return client.get<BulkShipmentDto[]>(`cusExpDec.listBulkShipments?decId=${decId}`);
  },
};

export default cusExpDecApi;
