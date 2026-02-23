import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { BulkOrderDto } from "@/application/model/dto/BulkOrderDto"
import type { BulkBudgetQuery } from "@/application/model/query/BulkBudgetQuery"
import type { BulkBudgetDto } from "@/application/model/dto/BulkBudgetDto"
import type { BulkBudgetMaterialDto } from "@/application/model/dto/BulkBudgetMaterialDto"
import type { BudgetSaveCommand } from "@/application/model/command/BudgetSaveCommand";
import type { BulkBudgetItemDto } from "@/application/model/dto/BulkBudgetItemDto"

const bulkBudgetApi = {
  query(params: BulkBudgetQuery, page: PageQuery) {
    return http.get<PageResult<BulkBudgetDto>>('bulkBudget.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<BulkBudgetDto>(`bulkBudget.getById?id=${id}`)
  },

  save(dto: BulkBudgetDto) {
    return http.post<BulkBudgetDto>('bulkBudget.save', dto)
  },

  delete(id: number) {
    return http.post(`bulkBudget.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<BulkBudgetDto>(`bulkBudget.submit?id=${id}`)
  },

  revoke(id: number) {
    return http.post<BulkBudgetDto>(`bulkBudget.revoke?id=${id}`)
  },

  saveBudgets(budgetId: number, commands: BudgetSaveCommand[]) {
    return http.post(`bulkBudget.saveBudgets?budgetId=${budgetId}`, commands);
  },

  addOrders(budgetId: number, orderIds: number[]) {
    return http.post<BulkBudgetDto>(`bulkBudget.addOrders?budgetId=${budgetId}`, orderIds)
  },

  removeOrders(budgetId: number, orderIds: number[]) {
    return http.post<BulkBudgetDto>(`bulkBudget.removeOrders?budgetId=${budgetId}`, orderIds)
  },

  listAvailableOrders(budgetId: number) {
    return http.get<BulkOrderDto[]>(`bulkBudget.listAvailableOrders?budgetId=${budgetId}`)
  },

  listBoundOrders(budgetId: number) {
    return http.get<BulkOrderDto[]>(`bulkBudget.listBoundOrders?budgetId=${budgetId}`)
  },

  saveMaterials(budgetId: number, materials: BulkBudgetMaterialDto[]) {
    return http.post<BulkBudgetMaterialDto[]>(`bulkBudget.saveMaterials?budgetId=${budgetId}`, materials)
  },

  deleteMaterials(materialIds: number[]) {
    return http.post(`bulkBudget.deleteMaterials`, materialIds)
  },

  listBudgetItems(budgetId: number) {
    return http.get<BulkBudgetItemDto[]>(`bulkBudget.listBudgetItems?budgetId=${budgetId}`)
  },

  importFromBom(budgetId: number) {
    return http.post<BulkBudgetMaterialDto[]>(`bulkBudget.importFromBom?budgetId=${budgetId}`)
  }
};

export default bulkBudgetApi;

