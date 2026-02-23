import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialPurchaseContractQuery} from "@/application/model/query/MaterialPurchaseContractQuery.ts";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import type { MaterialPurchaseDto } from "@/application/model/dto/MaterialPurchaseDto"
import type {MaterialPurchaseContractFeeDto} from "@/application/model/dto/MaterialPurchaseContractFeeDto.ts";
import type {MaterialPurchaseReceiverDto} from "@/application/model/dto/MaterialPurchaseReceiverDto.ts";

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

  setClause(contractId: number, command: { clauseId?: number; clauseContent?: string }) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.setClause?contractId=${contractId}`, command)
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

  saveItemFee(contractId: number, fee: MaterialPurchaseContractFeeDto) {
    return http.post<MaterialPurchaseContractFeeDto>(`MaterialPurchaseContract.saveItemFee?contractId=${contractId}`, fee)
  },

  deleteItemFee(contractId: number, itemId: number, feeId: number) {
    return http.post(`MaterialPurchaseContract.deleteItemFee?contractId=${contractId}&itemId=${itemId}&feeId=${feeId}`)
  },

  saveReceivers(contractId: number, dtos: MaterialPurchaseReceiverDto[]) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.saveReceivers?contractId=${contractId}`, dtos)
  },
};

export default materialPurchaseContractApi;

