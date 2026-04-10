import client from "@/framework/util/apiClient.ts";
import type {LogisticsBillRequestQuery} from "@/application/model/query/LogisticsBillRequestQuery.ts";
import type {LogisticsBillRequestDto} from "@/application/model/dto/LogisticsBillRequestDto.ts";
import type {LogisticsBillRequestItemDto} from "@/application/model/dto/LogisticsBillRequestItemDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const logisticsBillRequestApi = {
  query(params: LogisticsBillRequestQuery, page: PageQuery) {
    return client.get<PageResult<LogisticsBillRequestDto>>("logisticsBillRequest.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<LogisticsBillRequestDto>(`logisticsBillRequest.getById?id=${id}`);
  },

  save(data: LogisticsBillRequestDto) {
    return client.post<LogisticsBillRequestDto>("logisticsBillRequest.save", data);
  },

  saveLogisticsBill(billId: number, item: LogisticsBillRequestItemDto) {
    return client.post<LogisticsBillRequestDto>(`logisticsBillRequest.saveLogisticsBill?id=${billId}`, item);
  },

  removeLogisticsBill(billId: number, itemId: number) {
    return client.post<LogisticsBillRequestDto>(`logisticsBillRequest.removeLogisticsBill?id=${billId}&itemId=${itemId}`);
  },

  delete(id: number) {
    return client.post(`logisticsBillRequest.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<LogisticsBillRequestDto>(`logisticsBillRequest.submit?id=${id}`);
  },

  submitLogisticsBill(id: number, itemId: number) {
    return client.post<LogisticsBillRequestDto>(`logisticsBillRequest.submitLogisticsBill?id=${id}&itemId=${itemId}`);
  },

  revokeLogisticsBill(id: number, itemId: number) {
    return client.post<LogisticsBillRequestDto>(`logisticsBillRequest.revokeLogisticsBill?id=${id}&itemId=${itemId}`);
  },

  importLogisticsBills(id: number, file: File) {
    const formData = new FormData();
    formData.append("file", file);
    return client.post<LogisticsBillRequestItemIDto>(`logisticsBillRequest.importLogisticsBills?id=${id}`, formData);
  },

  saveDeptCompany(id: number, deptId: number, companyId?: number) {
    return client.post<LogisticsBillRequestDto>(
      `logisticsBillRequest.saveDeptCompany?id=${id}&deptId=${deptId}${companyId ? `&companyId=${companyId}` : ''}`
    );
  },

};

export interface LogisticsBillRequestItemIDto {
  success: boolean;
  message: string;
  successCount: number;
  failCount: number;
}

export default logisticsBillRequestApi;
