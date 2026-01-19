import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialReceiptQuery} from "@/application/model/query/MaterialReceiptQuery";
import type MaterialReceiptDto from "@/application/model/dto/MaterialReceiptDto.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type MaterialReceiptItemDto from "@/application/model/dto/MaterialReceiptItemDto.ts";

const materialReceiptApi = {
  query(params: MaterialReceiptQuery, page: PageQuery) {
    return http.get<PageResult<MaterialReceiptDto>>('materialReceipt.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<MaterialReceiptDto>(`materialReceipt.getById?id=${id}`)
  },

  save(dto: MaterialReceiptDto) {
    return http.post<MaterialReceiptDto>('materialReceipt.save', dto)
  },

  delete(id: number) {
    return http.post(`materialReceipt.delete?id=${id}`)
  },

  queryAvailableSchedules(receiptId: number) {
    return http.get<MaterialScheduleDto[]>(`materialReceipt.queryAvailableSchedules?receiptId=${receiptId}`)
  },

  addItemsFromSchedules(receiptId: number, scheduleIds: number[]) {
    return http.post<MaterialReceiptDto>(`materialReceipt.addItemsFromSchedules?receiptId=${receiptId}`, scheduleIds)
  },

  removeItem(receiptId: number, itemId: number) {
    return http.post<MaterialReceiptDto>(`materialReceipt.removeItem?receiptId=${receiptId}&itemId=${itemId}`)
  },

  updateItems(receiptId: number, items: MaterialReceiptItemDto[]) {
    return http.post<MaterialReceiptDto>(`materialReceipt.updateItems?receiptId=${receiptId}`, items)
  },

  submit(id: number) {
    return http.post<MaterialReceiptDto>(`materialReceipt.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<MaterialReceiptDto>(`materialReceipt.revoke?id=${id}`)
  },
};

export default materialReceiptApi;
