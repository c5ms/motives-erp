import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialPurchaseOrderQuery} from "@/application/model/query/MaterialPurchaseOrderQuery";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto";
import type {MaterialPurchaseItemDto} from "@/application/model/dto/MaterialPurchaseItemDto";
import type {MaterialPurchaseDetailDto} from "@/application/model/dto/MaterialPurchaseDetailDto";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto";
import type {MaterialPurchaseOtherFeeDto} from "@/application/model/dto/MaterialPurchaseOtherFeeDto";

const materialPurchaseOrderApi = {
  query(params: MaterialPurchaseOrderQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPurchaseOrderDto>>('materialPurchaseOrder.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<MaterialPurchaseOrderDto>(`materialPurchaseOrder.getById?id=${id}`)
  },

  save(dto: MaterialPurchaseOrderDto) {
    return http.post<MaterialPurchaseOrderDto>('materialPurchaseOrder.save', dto)
  },

  delete(id: number) {
    return http.post(`materialPurchaseOrder.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<MaterialPurchaseOrderDto>(`materialPurchaseOrder.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<MaterialPurchaseOrderDto>(`materialPurchaseOrder.revoke?id=${id}`)
  },

  saveItems(orderId: number, items: MaterialPurchaseItemDto[]) {
    return http.post<MaterialPurchaseItemDto[]>(`materialPurchaseOrder.saveItems?orderId=${orderId}`, items)
  },

  deleteItems(itemIds: number[]) {
    return http.post(`materialPurchaseOrder.deleteItems`, itemIds)
  },

  listItems(orderId: number) {
    return http.get<MaterialPurchaseItemDto[]>(`materialPurchaseOrder.listItems?orderId=${orderId}`)
  },

  listDetails(itemId: number) {
    return http.get<MaterialPurchaseDetailDto[]>(`materialPurchaseOrder.listDetails?itemId=${itemId}`)
  },

  listAvailableMaterialPlans(orderId: number) {
    return http.get<MaterialPlanDto[]>(`materialPurchaseOrder.listAvailableMaterialPlans?orderId=${orderId}`)
  },

  saveContract(orderId: number, contract: MaterialPurchaseContractDto) {
    return http.post<MaterialPurchaseContractDto>(`materialPurchaseOrder.saveContract?orderId=${orderId}`, contract)
  },

  submitContract(orderId: number) {
    return http.post<MaterialPurchaseContractDto>(`materialPurchaseOrder.submitContract?orderId=${orderId}`)
  },

  revokeContract(orderId: number) {
    return http.post<MaterialPurchaseContractDto>(`materialPurchaseOrder.revokeContract?orderId=${orderId}`)
  },

  regenerateContract(orderId: number) {
    return http.post<MaterialPurchaseContractDto>(`materialPurchaseOrder.regenerateContract?orderId=${orderId}`)
  },

  saveOtherFee(orderId: number, fee: MaterialPurchaseOtherFeeDto) {
    return http.post<MaterialPurchaseOtherFeeDto>(`materialPurchaseOrder.saveOtherFee?orderId=${orderId}`, fee)
  },

  deleteOtherFee(feeId: number) {
    return http.post(`materialPurchaseOrder.deleteOtherFee?feeId=${feeId}`)
  },

  listOtherFees(orderId: number) {
    return http.get<MaterialPurchaseOtherFeeDto[]>(`materialPurchaseOrder.listOtherFees?orderId=${orderId}`)
  },

  submitOtherFee(feeId: number) {
    return http.post<MaterialPurchaseOtherFeeDto>(`materialPurchaseOrder.submitOtherFee?feeId=${feeId}`)
  },

  revokeOtherFee(feeId: number) {
    return http.post<MaterialPurchaseOtherFeeDto>(`materialPurchaseOrder.revokeOtherFee?feeId=${feeId}`)
  },

  listAvailableSalesOrderIds(orderId: number) {
    return http.get<number[]>(`materialPurchaseOrder.listAvailableSalesOrderIds?orderId=${orderId}`)
  }
};

export default materialPurchaseOrderApi;

