import client from "@/framework/util/apiClient.ts";
import type {MaterialPurchaseReturnQuery} from "@/application/model/query/MaterialPurchaseReturnQuery";
import type { MaterialPurchaseReturnDto } from "@/application/model/dto/MaterialPurchaseReturnDto"
import type { MaterialPurchaseReturnItemDto } from "@/application/model/dto/MaterialPurchaseReturnItemDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const materialPurchaseReturnApi = {
  query(params: MaterialPurchaseReturnQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseReturnDto>>('materialPurchaseReturn.query', {...params, ...page})
  },

  getById(id: number) {
    return client.get<MaterialPurchaseReturnDto>(`materialPurchaseReturn.getById?id=${id}`)
  },

  save(dto: MaterialPurchaseReturnDto) {
    return client.post<MaterialPurchaseReturnDto>('materialPurchaseReturn.save', dto)
  },

  delete(id: number) {
    return client.post(`materialPurchaseReturn.delete?id=${id}`)
  },

  listReturnableReceiptItems(returnId: number) {
    return client.get<MaterialPurchaseReturnItemDto[]>(`materialPurchaseReturn.listReturnableReceiptItems?returnId=${returnId}`)
  },

  addItemsFromReceiptItems(returnId: number, itemDtos: MaterialPurchaseReturnItemDto[]) {
    return client.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.addItemsFromReceiptItems?returnId=${returnId}`, itemDtos)
  },

  removeItem(returnId: number, itemId: number) {
    return client.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.removeItem?returnId=${returnId}&itemId=${itemId}`)
  },

  updateItems(returnId: number, items: MaterialPurchaseReturnItemDto[]) {
    return client.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.updateItems?returnId=${returnId}`, items)
  },

  submit(id: number) {
    return client.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.submit?id=${id}`)
  },

  revoke(id: number) {
    return client.post<MaterialPurchaseReturnDto>(`materialPurchaseReturn.revoke?id=${id}`)
  },
};

export default materialPurchaseReturnApi;
