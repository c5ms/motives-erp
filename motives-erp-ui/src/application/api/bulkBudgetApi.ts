import client from '@/framework/util/apiClient.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import type { BulkBudgetQuery } from '@/application/model/query/BulkBudgetQuery';
import type { BulkBudgetDto } from '@/application/model/dto/BulkBudgetDto';
import type { BulkBudgetMaterialDto } from '@/application/model/dto/BulkBudgetMaterialDto';
import type { BudgetSaveCommand } from '@/application/model/command/BudgetSaveCommand';
import type { BulkBudgetItemDto } from '@/application/model/dto/BulkBudgetItemDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const bulkBudgetApi = {
  query(params: BulkBudgetQuery, page: PageQuery) {
    return client.get<PageResult<BulkBudgetDto>>('bulkBudget.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<BulkBudgetDto>(`bulkBudget.getById?id=${id}`);
  },

  save(dto: BulkBudgetDto) {
    return client.post<BulkBudgetDto>('bulkBudget.save', dto);
  },

  delete(id: number) {
    return client.post(`bulkBudget.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<BulkBudgetDto>(`bulkBudget.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<BulkBudgetDto>(`bulkBudget.revoke?id=${id}`);
  },

  saveBudgets(budgetId: number, commands: BudgetSaveCommand[]) {
    return client.post(`bulkBudget.saveBudgets?budgetId=${budgetId}`, commands);
  },

  addOrders(budgetId: number, orderIds: number[]) {
    return client.post<BulkBudgetDto>(`bulkBudget.addOrders?budgetId=${budgetId}`, orderIds);
  },

  removeOrders(budgetId: number, orderIds: number[]) {
    return client.post<BulkBudgetDto>(`bulkBudget.removeOrders?budgetId=${budgetId}`, orderIds);
  },

  listAvailableOrders(budgetId: number) {
    return client.get<BulkOrderDto[]>(`bulkBudget.listAvailableOrders?budgetId=${budgetId}`);
  },

  saveMaterials(budgetId: number, materials: BulkBudgetMaterialDto[]) {
    return client.post<BulkBudgetMaterialDto[]>(`bulkBudget.saveMaterials?budgetId=${budgetId}`, materials);
  },

  deleteMaterials(materialIds: number[]) {
    return client.post(`bulkBudget.deleteMaterials`, materialIds);
  },

  listBudgetItems(budgetId: number) {
    return client.get<BulkBudgetItemDto[]>(`bulkBudget.listBudgetItems?budgetId=${budgetId}`);
  },
};

export default bulkBudgetApi;
