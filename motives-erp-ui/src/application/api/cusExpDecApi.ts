import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { CusExpDecDto } from "@/application/model/dto/CusExpDecDto.ts";
import type { CusExpDecFeeDto } from "@/application/model/dto/CusExpDecFeeDto.ts";
import type { CusExpDecQuery } from "@/application/model/query/CusExpDecQuery.ts";
import type { CusExpRequestDto } from "@/application/model/dto/CusExpRequestDto.ts";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto.ts";

const cusExpDecApi = {
  query(params: CusExpDecQuery, page: PageQuery) {
    return http.get<PageResult<CusExpDecDto>>("cusExpDec.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<CusExpDecDto>(`cusExpDec.getById?id=${id}`);
  },

  create(companyId?: number) {
    const url = companyId != null ? `cusExpDec.create?companyId=${companyId}` : "cusExpDec.create";
    return http.post<CusExpDecDto>(url, {});
  },

  save(dto: CusExpDecDto) {
    return http.post<CusExpDecDto>("cusExpDec.save", dto);
  },

  delete(id: number) {
    return http.post(`cusExpDec.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<CusExpDecDto>(`cusExpDec.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<CusExpDecDto>(`cusExpDec.revoke?id=${id}`);
  },

  updateFees(decId: number, fees: CusExpDecFeeDto[]) {
    return http.post<CusExpDecDto>(`cusExpDec.updateFees?decId=${decId}`, fees);
  },

  addCusExpRequests(decId: number, requestIds: number[]) {
    return http.post<CusExpDecDto>(`cusExpDec.addCusExpRequests?decId=${decId}`, requestIds);
  },

  removeCusExpRequests(decId: number, requestIds: number[]) {
    return http.post<CusExpDecDto>(`cusExpDec.removeCusExpRequests?decId=${decId}`, requestIds);
  },

  listBoundCusExpRequests(decId: number) {
    return http.get<CusExpRequestDto[]>(`cusExpDec.listBoundCusExpRequests?decId=${decId}`);
  },

  listAvailableCusExpRequests(decId: number) {
    return http.get<CusExpRequestDto[]>(`cusExpDec.listAvailableCusExpRequests?decId=${decId}`);
  },

  listBulkShipments(decId: number) {
    return http.get<BulkShipmentDto[]>(`cusExpDec.listBulkShipments?decId=${decId}`);
  },
};

export default cusExpDecApi;
