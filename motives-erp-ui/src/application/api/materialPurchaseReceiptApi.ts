import client from "@/framework/util/apiClient.ts";
import type { MaterialPurchaseReceiptQuery } from "@/application/model/query/MaterialPurchaseReceiptQuery";
import type { MaterialPurchaseReceiptDto } from "@/application/model/dto/MaterialPurchaseReceiptDto"
import type { MaterialPurchaseScheduleDto } from "@/application/model/dto/MaterialPurchaseScheduleDto"
import type { MaterialPurchaseReceiptItemDto } from "@/application/model/dto/MaterialPurchaseReceiptItemDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const materialPurchaseReceiptApi = {
  query(params: MaterialPurchaseReceiptQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseReceiptDto>>('materialPurchaseReceipt.query', {...params, ...page})
  },

  getById(id: number) {
    return client.get<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.getById?id=${id}`)
  },

  search(keyword: string) {
    return client.get<PageResult<MaterialPurchaseReceiptDto>>('materialPurchaseReceipt.search', {keyword})
  },

  save(dto: MaterialPurchaseReceiptDto) {
    return client.post<MaterialPurchaseReceiptDto>('materialPurchaseReceipt.save', dto)
  },

  delete(id: number) {
    return client.post(`materialPurchaseReceipt.delete?id=${id}`)
  },

  listAvailablePurchase(receiptId: number) {
    return client.get<MaterialPurchaseScheduleDto[]>(`materialPurchaseReceipt.listAvailablePurchase?receiptId=${receiptId}`)
  },

  addItemsFromPurchases(receiptId: number, purchaseIds: number[]) {
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.addItemsFromPurchases?receiptId=${receiptId}`, purchaseIds)
  },

  removeItem(receiptId: number, itemId: number) {
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.removeItem?receiptId=${receiptId}&itemId=${itemId}`)
  },

  updateItems(receiptId: number, items: MaterialPurchaseReceiptItemDto[]) {
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.updateItems?receiptId=${receiptId}`, items)
  },

  submit(id: number) {
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.submit?id=${id}`)
  },

  revoke(id: number) {
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.revoke?id=${id}`)
  },
};

export default materialPurchaseReceiptApi;
