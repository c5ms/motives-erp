import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {MaterialPurchaseContractQuery} from "@/application/model/query/MaterialPurchaseContractQuery.ts";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import type { MaterialPurchaseScheduleDto } from "@/application/model/dto/MaterialPurchaseScheduleDto"
import type {MaterialPurchaseFeeDto} from "@/application/model/dto/MaterialPurchaseFeeDto.ts";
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

  listSchedules(contractId: number) {
    return http.get<MaterialPurchaseScheduleDto[]>(`MaterialPurchaseContract.listSchedules?contractId=${contractId}`)
  },

  queryAvailableSchedules(contractId: number) {
    return http.get<MaterialPurchaseScheduleDto[]>(`MaterialPurchaseContract.queryAvailableSchedules?contractId=${contractId}`)
  },

  addItemsFromSchedules(contractId: number, scheduleIds: number[]) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.addItemsFromSchedules?contractId=${contractId}`, scheduleIds)
  },

  removeItem(contractId: number, purchaseId: number) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.removeItem?contractId=${contractId}&purchaseId=${purchaseId}`)
  },

  regenerateContract(contractId: number) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.regenerateContract?contractId=${contractId}`)
  },

  saveItemFee(contractId: number, purchaseFee: MaterialPurchaseFeeDto) {
    return http.post<MaterialPurchaseFeeDto>(`MaterialPurchaseContract.saveItemFee?contractId=${contractId}`, purchaseFee)
  },

  deleteItemFee(contractId: number, purchaseId: number, feeId: number) {
    return http.post(`MaterialPurchaseContract.deleteItemFee?contractId=${contractId}&purchaseId=${purchaseId}&feeId=${feeId}`)
  },

  saveReceivers(contractId: number, dtos: MaterialPurchaseReceiverDto[]) {
    return http.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.saveReceivers?contractId=${contractId}`, dtos)
  },
};

export default materialPurchaseContractApi;

