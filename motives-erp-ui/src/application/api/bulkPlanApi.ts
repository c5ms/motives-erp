import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type BulkPlanQuery from "@/application/model/query/BulkPlanQuery.ts";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import type BulkBomDto from "@/application/model/dto/BulkBomDto.ts";
import type BudgetSaveCommand from "@/application/model/command/BudgetSaveCommand";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";

const bulkPlanApi = {
  query(params: BulkPlanQuery, page: PageQuery) {
    return http.get<PageResult<BulkPlanDto>>('bulkPlan.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<BulkPlanDto>(`bulkPlan.getById?id=${id}`)
  },

  save(dto: BulkPlanDto) {
    return http.post<BulkPlanDto>('bulkPlan.save', dto)
  },

  delete(id: number) {
    return http.post(`bulkPlan.delete?id=${id}`)
  },

  addOrders(planId: number, orderIds: number[]) {
    return http.post<BulkPlanDto>(`bulkPlan.addOrders?planId=${planId}`, orderIds)
  },

  removeOrders(planId: number, orderIds: number[]) {
    return http.post<BulkPlanDto>(`bulkPlan.removeOrders?planId=${planId}`, orderIds)
  },

  listAvailableOrders(planId: number) {
    return http.get<BulkOrderDto[]>(`bulkPlan.listAvailableOrders?planId=${planId}`)
  },

  listBoundOrders(planId: number) {
    return http.get<BulkOrderDto[]>(`bulkPlan.listBoundOrders?planId=${planId}`)
  },

  submit(id: number) {
    return http.post<BulkPlanDto>(`bulkPlan.submit?planId=${id}`)
  },

  close(id: number) {
    return http.post<BulkPlanDto>(`bulkPlan.close?planId=${id}`)
  },

  reopen(id: number) {
    return http.post<BulkPlanDto>(`bulkPlan.reopen?planId=${id}`)
  },

  submitMaterials(planId: number) {
    return http.post(`bulkPlan.submitMaterials?planId=${planId}`);
  },

  listMaterialPlan(planId: number) {
    return http.get<MaterialPlanDto[]>(`bulkPlan.listMaterialPlanV2?planId=${planId}`);
  },

  createBom(planId: number) {
    return http.post<BulkBomDto>(`bulkPlan.createBom?planId=${planId}`);
  },

  saveBom(dto: BulkBomDto) {
    return http.post<BulkBomDto>('bulkPlan.saveBom', dto);
  },

  deleteBom(bomId: number) {
    return http.post(`bulkPlan.deleteBom?bomId=${bomId}`);
  }
};

export default bulkPlanApi;
