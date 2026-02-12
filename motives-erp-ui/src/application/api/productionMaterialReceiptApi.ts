import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ProductionMaterialReceiptQuery} from "@/application/model/query/ProductionMaterialReceiptQuery";
import type ProductionMaterialReceiptDto from "@/application/model/dto/ProductionMaterialReceiptDto.ts";
import type MaterialPurchaseDto from "@/application/model/dto/MaterialPurchaseDto.ts";
import type ProductionMaterialReceiptItemDto from "@/application/model/dto/ProductionMaterialReceiptItemDto.ts";

const productionMaterialReceiptApi = {
  query(params: ProductionMaterialReceiptQuery, page: PageQuery) {
    return http.get<PageResult<ProductionMaterialReceiptDto>>('productionMaterialReceipt.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ProductionMaterialReceiptDto>(`productionMaterialReceipt.getById?id=${id}`)
  },

  save(dto: ProductionMaterialReceiptDto) {
    return http.post<ProductionMaterialReceiptDto>('productionMaterialReceipt.save', dto)
  },

  delete(id: number) {
    return http.post(`productionMaterialReceipt.delete?id=${id}`)
  },

  queryAvailableSchedules(receiptId: number) {
    return http.get<MaterialPurchaseDto[]>(`productionMaterialReceipt.queryAvailableSchedules?receiptId=${receiptId}`)
  },

  addItemsFromSchedules(receiptId: number, scheduleIds: number[]) {
    return http.post<ProductionMaterialReceiptDto>(`productionMaterialReceipt.addItemsFromSchedules?receiptId=${receiptId}`, scheduleIds)
  },

  removeItem(receiptId: number, itemId: number) {
    return http.post<ProductionMaterialReceiptDto>(`productionMaterialReceipt.removeItem?receiptId=${receiptId}&itemId=${itemId}`)
  },

  updateItems(receiptId: number, items: ProductionMaterialReceiptItemDto[]) {
    return http.post<ProductionMaterialReceiptDto>(`productionMaterialReceipt.updateItems?receiptId=${receiptId}`, items)
  },

  submit(id: number) {
    return http.post<ProductionMaterialReceiptDto>(`productionMaterialReceipt.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<ProductionMaterialReceiptDto>(`productionMaterialReceipt.revoke?id=${id}`)
  },
};

export default productionMaterialReceiptApi;
