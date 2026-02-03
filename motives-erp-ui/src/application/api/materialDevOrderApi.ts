import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type MaterialDevOrderQuery from "@/application/model/query/MaterialDevOrderQuery.ts";
import type MaterialDevOrderDto from "@/application/model/dto/MaterialDevOrderDto.ts";
import type MaterialDevRequirementDto from "@/application/model/dto/MaterialDevRequirementDto.ts";
import type MaterialDevRecordDto from "@/application/model/dto/MaterialDevRecordDto.ts";

const materialDevOrderApi = {
  query(params: MaterialDevOrderQuery, page: PageQuery) {
    return http.get<PageResult<MaterialDevOrderDto>>("materialDevOrder.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<MaterialDevOrderDto>(`materialDevOrder.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<MaterialDevOrderDto>(`materialDevOrder.getByNo?no=${encodeURIComponent(no)}`);
  },

  save(dto: MaterialDevOrderDto) {
    return http.post<MaterialDevOrderDto>("materialDevOrder.save", dto);
  },

  delete(id: number) {
    return http.post<void>(`materialDevOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<MaterialDevOrderDto>(`materialDevOrder.submit?id=${id}`);
  },

  start(id: number) {
    return http.post<MaterialDevOrderDto>(`materialDevOrder.start?id=${id}`);
  },

  complete(id: number) {
    return http.post<MaterialDevOrderDto>(`materialDevOrder.complete?id=${id}`);
  },

  saveRequirements(orderId: number, requirements: MaterialDevRequirementDto[]) {
    return http.post<MaterialDevRequirementDto[]>(`materialDevOrder.saveRequirements?orderId=${orderId}`, requirements);
  },

  deleteRequirements(orderId: number, requirementIds: number[]) {
    return http.post<void>(`materialDevOrder.deleteRequirements?orderId=${orderId}`, requirementIds);
  },

  saveRecords(orderId: number, records: MaterialDevRecordDto[]) {
    return http.post<MaterialDevRecordDto[]>(`materialDevOrder.saveRecords?orderId=${orderId}`, records);
  },

  deleteRecords(orderId: number, recordIds: number[]) {
    return http.post<void>(`materialDevOrder.deleteRecords?orderId=${orderId}`, recordIds);
  },
};

export default materialDevOrderApi;
