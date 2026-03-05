import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ShareBillRequestQuery} from "@/application/model/query/ShareBillRequestQuery.ts";
import type {ShareBillRequestDto} from "@/application/model/dto/ShareBillRequestDto.ts";
import type {ShareLogisticsBillDto} from "@/application/model/dto/ShareLogisticsBillDto.ts";

const shareBillRequestApi = {
  query(params: ShareBillRequestQuery, page: PageQuery) {
    return http.get<PageResult<ShareBillRequestDto>>("shareBillRequest.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<ShareBillRequestDto>(`shareBillRequest.getById?id=${id}`);
  },

  save(data: ShareBillRequestDto) {
    return http.post<ShareBillRequestDto>("shareBillRequest.save", data);
  },

  saveLogisticsBill(billId: number, item: ShareLogisticsBillDto) {
    return http.post<ShareBillRequestDto>(`shareBillRequest.saveLogisticsBill?id=${billId}`, item);
  },

  removeLogisticsBill(billId: number, itemId: number) {
    return http.post<ShareBillRequestDto>(`shareBillRequest.removeLogisticsBill?id=${billId}&itemId=${itemId}`);
  },

  delete(id: number) {
    return http.post(`shareBillRequest.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<ShareBillRequestDto>(`shareBillRequest.submit?id=${id}`);
  },

  submitLogisticsBill(id: number, itemId: number) {
    return http.post<ShareBillRequestDto>(`shareBillRequest.submitLogisticsBill?id=${id}&itemId=${itemId}`);
  },

  revokeLogisticsBill(id: number, itemId: number) {
    return http.post<ShareBillRequestDto>(`shareBillRequest.revokeLogisticsBill?id=${id}&itemId=${itemId}`);
  },

  importLogisticsBills(id: number, file: File) {
    const formData = new FormData();
    formData.append("file", file);
    return http.post<ShareLogisticsBillIDto>(`shareBillRequest.importLogisticsBills?id=${id}`, formData);
  },

};

export interface ShareLogisticsBillIDto {
  success: boolean;
  message: string;
  successCount: number;
  failCount: number;
}

export default shareBillRequestApi;

