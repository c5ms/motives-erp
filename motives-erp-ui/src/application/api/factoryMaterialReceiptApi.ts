import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {FactoryMaterialReceiptQuery} from "@/application/model/query/FactoryMaterialReceiptQuery";
import type FactoryMaterialReceiptDto from "@/application/model/dto/FactoryMaterialReceiptDto.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type FactoryMaterialReceiptItemDto from "@/application/model/dto/FactoryMaterialReceiptItemDto.ts";

const factoryMaterialReceiptApi = {
  query(params: FactoryMaterialReceiptQuery, page: PageQuery) {
    return http.get<PageResult<FactoryMaterialReceiptDto>>('factoryMaterialReceipt.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<FactoryMaterialReceiptDto>(`factoryMaterialReceipt.getById?id=${id}`)
  },

  save(dto: FactoryMaterialReceiptDto) {
    return http.post<FactoryMaterialReceiptDto>('factoryMaterialReceipt.save', dto)
  },

  delete(id: number) {
    return http.post(`factoryMaterialReceipt.delete?id=${id}`)
  },

  queryAvailableSchedules(receiptId: number) {
    return http.get<MaterialScheduleDto[]>(`factoryMaterialReceipt.queryAvailableSchedules?receiptId=${receiptId}`)
  },

  addItemsFromSchedules(receiptId: number, scheduleIds: number[]) {
    return http.post<FactoryMaterialReceiptDto>(`factoryMaterialReceipt.addItemsFromSchedules?receiptId=${receiptId}`, scheduleIds)
  },

  removeItem(receiptId: number, itemId: number) {
    return http.post<FactoryMaterialReceiptDto>(`factoryMaterialReceipt.removeItem?receiptId=${receiptId}&itemId=${itemId}`)
  },

  updateItems(receiptId: number, items: FactoryMaterialReceiptItemDto[]) {
    return http.post<FactoryMaterialReceiptDto>(`factoryMaterialReceipt.updateItems?receiptId=${receiptId}`, items)
  },

  submit(id: number) {
    return http.post<FactoryMaterialReceiptDto>(`factoryMaterialReceipt.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<FactoryMaterialReceiptDto>(`factoryMaterialReceipt.revoke?id=${id}`)
  },
};

export default factoryMaterialReceiptApi;
