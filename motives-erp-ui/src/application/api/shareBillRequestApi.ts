import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ShareBillRequestQuery} from "@/application/model/query/ShareBillRequestQuery.ts";
import type {ShareBillRequestDto} from "@/application/model/dto/ShareBillRequestDto.ts";
import type {ShareLogisticsBillDto} from "@/application/model/dto/ShareLogisticsBillDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const shareBillRequestApi = {
  query(params: ShareBillRequestQuery, page: PageQuery) {
    return client.get<PageResult<ShareBillRequestDto>>("shareBillRequest.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<ShareBillRequestDto>(`shareBillRequest.getById?id=${id}`);
  },

  save(data: ShareBillRequestDto) {
    return client.post<ShareBillRequestDto>("shareBillRequest.save", data);
  },

  saveLogisticsBill(billId: number, item: ShareLogisticsBillDto) {
    return client.post<ShareBillRequestDto>(`shareBillRequest.saveLogisticsBill?id=${billId}`, item);
  },

  removeLogisticsBill(billId: number, itemId: number) {
    return client.post<ShareBillRequestDto>(`shareBillRequest.removeLogisticsBill?id=${billId}&itemId=${itemId}`);
  },

  delete(id: number) {
    return client.post(`shareBillRequest.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<ShareBillRequestDto>(`shareBillRequest.submit?id=${id}`);
  },

  submitLogisticsBill(id: number, itemId: number) {
    return client.post<ShareBillRequestDto>(`shareBillRequest.submitLogisticsBill?id=${id}&itemId=${itemId}`);
  },

  revokeLogisticsBill(id: number, itemId: number) {
    return client.post<ShareBillRequestDto>(`shareBillRequest.revokeLogisticsBill?id=${id}&itemId=${itemId}`);
  },

  importLogisticsBills(id: number, file: File) {
    const formData = new FormData();
    formData.append("file", file);
    return client.post<ShareLogisticsBillIDto>(`shareBillRequest.importLogisticsBills?id=${id}`, formData);
  },

};

export interface ShareLogisticsBillIDto {
  success: boolean;
  message: string;
  successCount: number;
  failCount: number;
}

export default shareBillRequestApi;

