import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type TechnicManualQuery from "@/application/model/query/TechnicManualQuery.ts";
import type TechnicManualDto from "@/application/model/dto/TechnicManualDto.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type TechnicManualDescriptionCommand from "@/application/model/command/TechnicManualDescriptionCommand.ts";

const technicManualApi = {
  query(params: TechnicManualQuery, page: PageQuery) {
    return http.get<PageResult<TechnicManualDto>>("technicManual.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<TechnicManualDto>(`technicManual.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<TechnicManualDto>(`technicManual.getByNo?no=${no}`);
  },

  save(technicManual: TechnicManualDto) {
    return http.post<TechnicManualDto>("technicManual.save", technicManual);
  },

  delete(id: number) {
    return http.post(`technicManual.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<TechnicManualDto>(`technicManual.submit?id=${id}`);
  },

  addOrders(technicManualId: number, orderIds: number[]) {
    return http.post<TechnicManualDto>(`technicManual.addOrders?technicManualId=${technicManualId}`, orderIds);
  },

  removeOrders(technicManualId: number, orderIds: number[]) {
    return http.post<TechnicManualDto>(`technicManual.removeOrders?technicManualId=${technicManualId}`, orderIds);
  },

  listAvailableOrders(technicManualId: number) {
    return http.get<BulkOrderDto[]>(`technicManual.listAvailableOrders?technicManualId=${technicManualId}`);
  },

  listBoundOrders(technicManualId: number) {
    return http.get<BulkOrderDto[]>(`technicManual.listBoundOrders?technicManualId=${technicManualId}`);
  },

  saveFiles(id: number, fileIds: number[]) {
    return http.post<TechnicManualDto>(`technicManual.saveFiles?id=${id}`, fileIds);
  },

};

export default technicManualApi;
