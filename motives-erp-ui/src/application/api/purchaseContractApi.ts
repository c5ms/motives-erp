import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {PurchaseContractQuery} from "@/application/model/query/PurchaseContractQuery";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type {PurchaseOtherFeeDto} from "@/application/model/dto/PurchaseOtherFeeDto.ts";

const purchaseContractApi = {
  query(params: PurchaseContractQuery, page: PageQuery) {
    return http.get<PageResult<PurchaseContractDto>>('purchaseContract.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<PurchaseContractDto>(`purchaseContract.getById?id=${id}`)
  },

  save(dto: PurchaseContractDto) {
    return http.post<PurchaseContractDto>('purchaseContract.save', dto)
  },

  delete(id: number) {
    return http.post(`purchaseContract.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<PurchaseContractDto>(`purchaseContract.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<PurchaseContractDto>(`purchaseContract.revoke?id=${id}`)
  },

  queryAvailableSchedules(contractId: number) {
    return http.get<MaterialScheduleDto[]>(`purchaseContract.queryAvailableSchedules?contractId=${contractId}`)
  },

  addItemsFromSchedules(contractId: number, scheduleIds: number[]) {
    return http.post<PurchaseContractDto>(`purchaseContract.addItemsFromSchedules?contractId=${contractId}`, scheduleIds)
  },

  removeItem(contractId: number, itemId: number) {
    return http.post<PurchaseContractDto>(`purchaseContract.removeItem?contractId=${contractId}&itemId=${itemId}`)
  },

  regenerateContract(contractId: number) {
    return http.post<PurchaseContractDto>(`purchaseContract.regenerateContract?contractId=${contractId}`)
  },

  saveOtherFee(contractId: number, fee: PurchaseOtherFeeDto) {
    return http.post<PurchaseOtherFeeDto>(`purchaseContract.saveOtherFee?contractId=${contractId}`, fee)
  },

  deleteOtherFee(feeId: number) {
    return http.post(`purchaseContract.deleteOtherFee?feeId=${feeId}`)
  },

  listOtherFees(contractId: number) {
    return http.get<PurchaseOtherFeeDto[]>(`purchaseContract.listOtherFees?contractId=${contractId}`)
  },

  submitOtherFee(feeId: number) {
    return http.post<PurchaseOtherFeeDto>(`purchaseContract.submitOtherFee?feeId=${feeId}`)
  },

  revokeOtherFee(feeId: number) {
    return http.post<PurchaseOtherFeeDto>(`purchaseContract.revokeOtherFee?feeId=${feeId}`)
  },

  listAvailableSalesOrderIds(contractId: number) {
    return http.get<number[]>(`purchaseContract.listAvailableSalesOrderIds?contractId=${contractId}`)
  },
};

export default purchaseContractApi;

