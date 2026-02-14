import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialPurchaseReturnQuery} from "@/application/model/query/MaterialPurchaseReturnQuery";
import type MaterialPurchaseReturnDto from "@/application/model/dto/MaterialPurchaseReturnDto.ts";
import type MaterialPurchaseReceiptDto from "@/application/model/dto/MaterialPurchaseReceiptDto.ts";
import type MaterialPurchaseReturnItemDto from "@/application/model/dto/MaterialPurchaseReturnItemDto.ts";

const materialPurchaseReturnApi = {
  query(params: MaterialPurchaseReturnQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPurchaseReturnDto>>('materialPurchaseReturn.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<MaterialPurchaseReturnDto>(`materialPurchaseReturn.getById?id=${id}`)
  },

  save(dto: MaterialPurchaseReturnDto) {
    return http.post<MaterialPurchaseReturnDto>('materialPurchaseReturn.save', dto)
  },

  delete(id: number) {
    return http.post(`materialPurchaseReturn.delete?id=${id}`)
  },

  listEffectiveReceipts() {
    return http.get<MaterialPurchaseReceiptDto[]>('materialPurchaseReturn.listEffectiveReceipts')
  },

  getReceiptById(receiptId: number) {
    return http.get<MaterialPurchaseReceiptDto>(`materialPurchaseReturn.getReceiptById?receiptId=${receiptId}`)
  },

  listReturnableReceiptItems(returnId: number) {
    return http.get<MaterialPurchaseReturnItemDto[]>(`materialPurchaseReturn.listReturnableReceiptItems?returnId=${returnId}`)
  },

  addItemsFromReceiptItems(returnId: number, itemDtos: MaterialPurchaseReturnItemDto[]) {
    return http.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.addItemsFromReceiptItems?returnId=${returnId}`, itemDtos)
  },

  removeItem(returnId: number, itemId: number) {
    return http.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.removeItem?returnId=${returnId}&itemId=${itemId}`)
  },

  updateItems(returnId: number, items: MaterialPurchaseReturnItemDto[]) {
    return http.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.updateItems?returnId=${returnId}`, items)
  },

  submit(id: number) {
    return http.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.revoke?id=${id}`)
  },
};

export default materialPurchaseReturnApi;
