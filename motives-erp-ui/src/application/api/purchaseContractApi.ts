import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {PurchaseContractQuery} from "@/application/model/query/PurchaseContractQuery";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type {PurchaseContractItemFeeDto} from "@/application/model/dto/PurchaseContractItemFeeDto.ts";
import type {PurchaseContractReceiveFactoryDto} from "@/application/model/dto/PurchaseContractReceiveFactoryDto.ts";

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

  review(id: number) {
    return http.post<PurchaseContractDto>(`purchaseContract.review?id=${id}`)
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

  saveItemFee(contractId: number, fee: PurchaseContractItemFeeDto) {
    return http.post<PurchaseContractItemFeeDto>(`purchaseContract.saveItemFee?contractId=${contractId}`, fee)
  },

  deleteItemFee(contractId: number, itemId: number, feeId: number) {
    return http.post(`purchaseContract.deleteItemFee?contractId=${contractId}&itemId=${itemId}&feeId=${feeId}`)
  },

  saveReceiveFactories(contractId: number, dtos: PurchaseContractReceiveFactoryDto[]) {
    return http.post<PurchaseContractDto>(`purchaseContract.saveReceiveFactories?contractId=${contractId}`, dtos)
  },
};

export default purchaseContractApi;

