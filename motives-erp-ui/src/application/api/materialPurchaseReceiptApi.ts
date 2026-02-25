import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { MaterialPurchaseReceiptQuery } from "@/application/model/query/MaterialPurchaseReceiptQuery";
import type { MaterialPurchaseReceiptDto } from "@/application/model/dto/MaterialPurchaseReceiptDto"
import type { MaterialPurchaseScheduleDto } from "@/application/model/dto/MaterialPurchaseScheduleDto"
import type { MaterialPurchaseReceiptItemDto } from "@/application/model/dto/MaterialPurchaseReceiptItemDto"

const materialPurchaseReceiptApi = {
  query(params: MaterialPurchaseReceiptQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPurchaseReceiptDto>>('materialPurchaseReceipt.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.getById?id=${id}`)
  },

  search(keyword: string) {
    return http.get<PageResult<MaterialPurchaseReceiptDto>>('materialPurchaseReceipt.search', {keyword})
  },

  save(dto: MaterialPurchaseReceiptDto) {
    return http.post<MaterialPurchaseReceiptDto>('materialPurchaseReceipt.save', dto)
  },

  delete(id: number) {
    return http.post(`materialPurchaseReceipt.delete?id=${id}`)
  },

  listAvailablePurchase(receiptId: number) {
    return http.get<MaterialPurchaseScheduleDto[]>(`materialPurchaseReceipt.listAvailablePurchase?receiptId=${receiptId}`)
  },

  addItemsFromPurchases(receiptId: number, purchaseIds: number[]) {
    return http.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.addItemsFromPurchases?receiptId=${receiptId}`, purchaseIds)
  },

  removeItem(receiptId: number, itemId: number) {
    return http.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.removeItem?receiptId=${receiptId}&itemId=${itemId}`)
  },

  updateItems(receiptId: number, items: MaterialPurchaseReceiptItemDto[]) {
    return http.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.updateItems?receiptId=${receiptId}`, items)
  },

  submit(id: number) {
    return http.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.revoke?id=${id}`)
  },
};

export default materialPurchaseReceiptApi;
