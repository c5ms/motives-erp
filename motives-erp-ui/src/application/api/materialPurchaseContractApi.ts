import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialPurchaseContractQuery} from "@/application/model/query/MaterialPurchaseContractQuery.ts";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import type MaterialPurchaseDto from "@/application/model/dto/MaterialPurchaseDto.ts";
import type {MaterialPurchaseContractItemFeeDto} from "@/application/model/dto/MaterialPurchaseContractItemFeeDto.ts";
import type {MaterialPurchaseContractReceiveFactoryDto} from "@/application/model/dto/MaterialPurchaseContractReceiveFactoryDto.ts";

const materialPurchaseContractApi = {
  query(params: MaterialPurchaseContractQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPurchaseContractDto>>('MaterialPurchaseContract.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<MaterialPurchaseContractDto>(`MaterialPurchaseContract.getById?id=${id}`)
  },

  search(keyword: string) {
    return http.get<PageResult<MaterialPurchaseContractDto>>('MaterialPurchaseContract.search', { keyword: keyword || '' })
  },

  save(dto: MaterialPurchaseContractDto) {
    return http.post<MaterialPurchaseContractDto>('MaterialPurchaseContract.save', dto)
  },

  delete(id: number) {
    return http.post(`MaterialPurchaseContract.delete?id=${id}`)
  },

  review(id: number) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.review?id=${id}`)
  },

  submit(id: number) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.revoke?id=${id}`)
  },

  queryAvailableSchedules(contractId: number) {
    return http.get<MaterialPurchaseDto[]>(`MaterialPurchaseContract.queryAvailableSchedules?contractId=${contractId}`)
  },

  addItemsFromSchedules(contractId: number, scheduleIds: number[]) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.addItemsFromSchedules?contractId=${contractId}`, scheduleIds)
  },

  removeItem(contractId: number, itemId: number) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.removeItem?contractId=${contractId}&itemId=${itemId}`)
  },

  regenerateContract(contractId: number) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.regenerateContract?contractId=${contractId}`)
  },

  saveItemFee(contractId: number, fee: MaterialPurchaseContractItemFeeDto) {
    return http.post<MaterialPurchaseContractItemFeeDto>(`MaterialPurchaseContract.saveItemFee?contractId=${contractId}`, fee)
  },

  deleteItemFee(contractId: number, itemId: number, feeId: number) {
    return http.post(`MaterialPurchaseContract.deleteItemFee?contractId=${contractId}&itemId=${itemId}&feeId=${feeId}`)
  },

  saveReceiveFactories(contractId: number, dtos: MaterialPurchaseContractReceiveFactoryDto[]) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.saveReceiveFactories?contractId=${contractId}`, dtos)
  },
};

export default materialPurchaseContractApi;

