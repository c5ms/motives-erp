import client from "@/framework/util/apiClient.ts";
import type {MaterialPurchaseContractQuery} from "@/application/model/query/MaterialPurchaseContractQuery.ts";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import type { MaterialPurchaseScheduleDto } from "@/application/model/dto/MaterialPurchaseScheduleDto"
import type {MaterialPurchaseFeeDto} from "@/application/model/dto/MaterialPurchaseFeeDto.ts";
import type {MaterialPurchaseContractEntryDto} from "@/application/model/dto/MaterialPurchaseContractEntryDto.ts";
import type {MaterialPurchaseScheduleQuery} from "@/application/model/query/MaterialPurchaseScheduleQuery.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const materialPurchaseContractApi = {
  query(params: MaterialPurchaseContractQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseContractDto>>('MaterialPurchaseContract.query', {...params, ...page})
  },

  getById(id: number) {
    return client.get<MaterialPurchaseContractDto>(`MaterialPurchaseContract.getById?id=${id}`)
  },

  search(keyword: string) {
    return client.get<PageResult<MaterialPurchaseContractDto>>('MaterialPurchaseContract.search', { keyword: keyword || '' })
  },

  save(dto: MaterialPurchaseContractDto) {
    return client.post<MaterialPurchaseContractDto>('MaterialPurchaseContract.save', dto)
  },

  setClause(contractId: number, command: { clauseId?: number; clauseContent?: string }) {
    return client.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.setClause?contractId=${contractId}`, command)
  },

  delete(id: number) {
    return client.post(`MaterialPurchaseContract.delete?id=${id}`)
  },

  review(id: number) {
    return client.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.review?id=${id}`)
  },

  submit(id: number) {
    return client.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.submit?id=${id}`)
  },

  revoke(id: number) {
    return client.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.revoke?id=${id}`)
  },

  listSchedules(contractId: number) {
    return client.get<MaterialPurchaseScheduleDto[]>(`MaterialPurchaseContract.listSchedules?contractId=${contractId}`)
  },

  listEntries(contractId: number) {
    return client.get<MaterialPurchaseContractEntryDto[]>(`MaterialPurchaseContract.listEntries?contractId=${contractId}`)
  },

  queryAvailableSchedules(contractId: number) {
    return client.get<MaterialPurchaseScheduleDto[]>(`MaterialPurchaseContract.queryAvailableSchedules?contractId=${contractId}`)
  },

  queryAvailableSchedulesPage(contractId: number, params: MaterialPurchaseScheduleQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseScheduleDto>>('MaterialPurchaseContract.queryAvailableSchedulesPage', {contractId, ...params, ...page})
  },

  addItemsFromSchedules(contractId: number, scheduleIds: number[]) {
    return client.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.addItemsFromSchedules?contractId=${contractId}`, scheduleIds)
  },

  removeItem(contractId: number, purchaseId: number) {
    return client.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.removeItem?contractId=${contractId}&purchaseId=${purchaseId}`)
  },

  regenerateContract(contractId: number) {
    return client.post<MaterialPurchaseContractDto>(`MaterialPurchaseContract.regenerateContract?contractId=${contractId}`)
  },

  saveItemFee(contractId: number, purchaseFee: MaterialPurchaseFeeDto) {
    return client.post<MaterialPurchaseFeeDto>(`MaterialPurchaseContract.saveItemFee?contractId=${contractId}`, purchaseFee)
  },

  deleteItemFee(contractId: number, purchaseId: number, feeId: number) {
    return client.post(`MaterialPurchaseContract.deleteItemFee?contractId=${contractId}&purchaseId=${purchaseId}&feeId=${feeId}`)
  },

  markEntryCompleted(entryId: number, completed: boolean) {
    return client.post<MaterialPurchaseContractEntryDto>(`MaterialPurchaseContract.markEntryCompleted?entryId=${entryId}&completed=${completed}`)
  },

  listAvailableForReceipt(keyword: string, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseContractDto>>('MaterialPurchaseContract.listAvailableForReceipt', { keyword: keyword || '', ...page })
  },
};

export default materialPurchaseContractApi;

