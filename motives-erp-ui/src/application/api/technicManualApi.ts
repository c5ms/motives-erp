import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type BulkTechnicQuery from "@/application/model/query/BulkTechnicQuery.ts";
import type BulkTechnicDto from "@/application/model/dto/BulkTechnicDto.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";

const technicManualApi = {
  query(params: BulkTechnicQuery, page: PageQuery) {
    return http.get<PageResult<BulkTechnicDto>>("technicManual.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<BulkTechnicDto>(`technicManual.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<BulkTechnicDto>(`technicManual.getByNo?no=${no}`);
  },

  save(bulkTechnic: BulkTechnicDto) {
    return http.post<BulkTechnicDto>("technicManual.save", bulkTechnic);
  },

  delete(id: number) {
    return http.post(`technicManual.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<BulkTechnicDto>(`technicManual.submit?id=${id}`);
  },

  addOrders(technicManualId: number, orderIds: number[]) {
    return http.post<BulkTechnicDto>(`technicManual.addOrders?technicManualId=${technicManualId}`, orderIds);
  },

  removeOrders(technicManualId: number, orderIds: number[]) {
    return http.post<BulkTechnicDto>(`technicManual.removeOrders?technicManualId=${technicManualId}`, orderIds);
  },

  listAvailableOrders(technicManualId: number) {
    return http.get<BulkOrderDto[]>(`technicManual.listAvailableOrders?technicManualId=${technicManualId}`);
  },

  listBoundOrders(technicManualId: number) {
    return http.get<BulkOrderDto[]>(`technicManual.listBoundOrders?technicManualId=${technicManualId}`);
  },

  saveFiles(id: number, fileIds: number[]) {
    return http.post<BulkTechnicDto>(`technicManual.saveFiles?id=${id}`, fileIds);
  },

};

export default technicManualApi;
