import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {FactoryMaterialReturnQuery} from "@/application/model/query/FactoryMaterialReturnQuery";
import type FactoryMaterialReturnDto from "@/application/model/dto/FactoryMaterialReturnDto.ts";
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";
import type FactoryMaterialReturnItemDto from "@/application/model/dto/FactoryMaterialReturnItemDto.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";

const factoryMaterialReturnApi = {
  query(params: FactoryMaterialReturnQuery, page: PageQuery) {
    return http.get<PageResult<FactoryMaterialReturnDto>>('factoryMaterialReturn.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<FactoryMaterialReturnDto>(`factoryMaterialReturn.getById?id=${id}`)
  },

  save(dto: FactoryMaterialReturnDto) {
    return http.post<FactoryMaterialReturnDto>('factoryMaterialReturn.save', dto)
  },

  delete(id: number) {
    return http.post(`factoryMaterialReturn.delete?id=${id}`)
  },

  queryAvailableInventories(returnSlipId: number) {
    return http.get<InventoryDto[]>(`factoryMaterialReturn.queryAvailableInventories?returnSlipId=${returnSlipId}`)
  },

  addItemsFromInventories(returnSlipId: number, inventoryIds: number[]) {
    return http.post<FactoryMaterialReturnDto>(`factoryMaterialReturn.addItemsFromInventories?returnSlipId=${returnSlipId}`, inventoryIds)
  },

  removeItem(returnSlipId: number, itemId: number) {
    return http.post<FactoryMaterialReturnDto>(`factoryMaterialReturn.removeItem?returnSlipId=${returnSlipId}&itemId=${itemId}`)
  },

  updateItems(returnSlipId: number, items: FactoryMaterialReturnItemDto[]) {
    return http.post<FactoryMaterialReturnDto>(`factoryMaterialReturn.updateItems?returnSlipId=${returnSlipId}`, items)
  },

  submit(id: number) {
    return http.post<FactoryMaterialReturnDto>(`factoryMaterialReturn.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<FactoryMaterialReturnDto>(`factoryMaterialReturn.revoke?id=${id}`)
  },

  listAvailableOrders(returnSlipId: number) {
    return http.get<BulkOrderDto[]>(`factoryMaterialReturn.listAvailableOrders?returnSlipId=${returnSlipId}`)
  },

  addItemsFromOrders(returnSlipId: number, orderIds: number[]) {
    return http.post<FactoryMaterialReturnDto>(`factoryMaterialReturn.addItemsFromOrders?returnSlipId=${returnSlipId}`, orderIds)
  },
};

export default factoryMaterialReturnApi;
