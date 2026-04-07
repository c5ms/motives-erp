import client from "@/framework/util/apiClient.ts";
import type { MaterialPurchaseReceiptQuery } from "@/application/model/query/MaterialPurchaseReceiptQuery";
import type { MaterialPurchaseReceiptDto, DeliveryInfo } from "@/application/model/dto/MaterialPurchaseReceiptDto"
import type { MaterialPurchaseContractEntryDto } from "@/application/model/dto/MaterialPurchaseContractEntryDto"
import type { MaterialPurchaseReceiptItemDto } from "@/application/model/dto/MaterialPurchaseReceiptItemDto"
import type { ProductionMaterialRequestDto } from "@/application/model/dto/ProductionMaterialRequestDto"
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

  listAvailableContractEntries(receiptId: number) {
    return client.get<MaterialPurchaseContractEntryDto[]>(`materialPurchaseReceipt.listAvailableContractEntries?receiptId=${receiptId}`)
  },

  addItem(receiptId: number, contractEntryId: number, productionMaterialRequestId: number, dispatchQty?: number) {
    const params = new URLSearchParams({
      receiptId: String(receiptId),
      contractEntryId: String(contractEntryId),
      productionMaterialRequestId: String(productionMaterialRequestId)
    });
    if (dispatchQty !== undefined) {
      params.append('dispatchQty', String(dispatchQty));
    }
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.addItem?${params.toString()}`)
  },

  addItemForPrepareMaterial(receiptId: number, contractEntryId: number, factoryId: number, receiveQty: number) {
    const params = new URLSearchParams({
      receiptId: String(receiptId),
      contractEntryId: String(contractEntryId),
      factoryId: String(factoryId),
      receiveQty: String(receiveQty)
    });
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.addItemForPrepareMaterial?${params.toString()}`)
  },

  addItems(receiptId: number, contractEntryId: number, requests: Array<{productionMaterialRequestId: number; dispatchQty?: number}>) {
    const params = new URLSearchParams({
      receiptId: String(receiptId),
      contractEntryId: String(contractEntryId)
    });
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.addItems?${params.toString()}`, requests);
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

  listAvailableProductionMaterialRequests(contractEntryId: number) {
    return client.get<ProductionMaterialRequestDto[]>(`materialPurchaseReceipt.listAvailableProductionMaterialRequests?contractEntryId=${contractEntryId}`)
  },

  saveDeliveryInfos(receiptId: number, deliveryInfos: DeliveryInfo[]) {
    return client.post<MaterialPurchaseReceiptDto>(`materialPurchaseReceipt.saveDeliveryInfos?receiptId=${receiptId}`, deliveryInfos)
  }
};

export default materialPurchaseReceiptApi;