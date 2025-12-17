import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ProductionOrderQuery} from "@/application/model/query/ProductionOrderQuery";
import type {ProductionOrderDto} from "@/application/model/dto/ProductionOrderDto";
import type {ProductionOrderItemDto} from "@/application/model/dto/ProductionOrderItemDto";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";
import type SysFileDto from "@/application/model/dto/SysFileDto.ts";
import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto";

const productionOrderApi = {
  query(params: ProductionOrderQuery, page: PageQuery) {
    return http.get<PageResult<ProductionOrderDto>>('productionOrder.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ProductionOrderDto>(`productionOrder.getById?id=${id}`)
  },

  save(dto: ProductionOrderDto) {
    return http.post<ProductionOrderDto>('productionOrder.save', dto)
  },

  submit(id: number) {
    return http.post<ProductionOrderDto>(`productionOrder.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<ProductionOrderDto>(`productionOrder.revoke?id=${id}`)
  },

  delete(id: number) {
    return http.post(`productionOrder.delete?id=${id}`)
  },

  addItemsFromPlans(orderId: number, planIds: number[]) {
    return http.post<ProductionOrderItemDto[]>(`productionOrder.addItemsFromPlans?orderId=${orderId}`, planIds)
  },

  listItems(orderId: number) {
    return http.get<ProductionOrderItemDto[]>(`productionOrder.listItems?orderId=${orderId}`)
  },

  deleteItems(itemIds: number[]) {
    return http.post(`productionOrder.deleteItems`, itemIds)
  },

  saveItem(item: ProductionOrderItemDto) {
    return http.post<ProductionOrderItemDto>(`productionOrder.saveItem`, item)
  },

  listAvailableProductionPlans(orderId: number) {
    return http.get<ProductionPlanDto[]>(`productionOrder.listAvailableProductionPlans?orderId=${orderId}`)
  },

  saveContract(orderId: number, contract: ProductionContractDto) {
    return http.post<ProductionContractDto>(`productionOrder.saveContract?orderId=${orderId}`, contract)
  },

  submitContract(orderId: number) {
    return http.post<ProductionContractDto>(`productionOrder.submitContract?orderId=${orderId}`)
  },

  revokeContract(orderId: number) {
    return http.post<ProductionContractDto>(`productionOrder.revokeContract?orderId=${orderId}`)
  },

  regenerateContract(orderId: number) {
    return http.post<ProductionContractDto>(`productionOrder.regenerateContract?orderId=${orderId}`)
  },
};

export default productionOrderApi;
