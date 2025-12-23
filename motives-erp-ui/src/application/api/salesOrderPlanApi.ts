import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto";
import type SalesOrderPlanQuery from "@/application/model/query/SalesOrderPlanQuery";
import type SalesOrderPlanDto from "@/application/model/dto/SalesOrderPlanDto";
import type SalesOrderMaterialDto from "@/application/model/dto/SalesOrderMaterialDto";
import type BudgetSaveCommand from "@/application/model/command/BudgetSaveCommand";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto";
import type MaterialPlanDtoV2 from "@/application/model/dto/MaterialPlanDtoV2";

const salesOrderPlanApi = {
  query(params: SalesOrderPlanQuery, page: PageQuery) {
    return http.get<PageResult<SalesOrderPlanDto>>('salesOrderPlan.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<SalesOrderPlanDto>(`salesOrderPlan.getById?id=${id}`)
  },

  save(dto: SalesOrderPlanDto) {
    return http.post<SalesOrderPlanDto>('salesOrderPlan.save', dto)
  },

  delete(id: number) {
    return http.post(`salesOrderPlan.delete?id=${id}`)
  },

  addOrders(planId: number, orderIds: number[]) {
    return http.post<SalesOrderPlanDto>(`salesOrderPlan.addOrders?planId=${planId}`, orderIds)
  },

  removeOrders(planId: number, orderIds: number[]) {
    return http.post<SalesOrderPlanDto>(`salesOrderPlan.removeOrders?planId=${planId}`, orderIds)
  },

  listAvailableOrders(planId: number) {
    return http.get<SalesOrderDto[]>(`salesOrderPlan.listAvailableOrders?planId=${planId}`)
  },

  listBoundOrders(planId: number) {
    return http.get<SalesOrderDto[]>(`salesOrderPlan.listBoundOrders?planId=${planId}`)
  },

  submit(id: number) {
    return http.post<SalesOrderPlanDto>(`salesOrderPlan.submit?planId=${id}`)
  },

  close(id: number) {
    return http.post<SalesOrderPlanDto>(`salesOrderPlan.close?planId=${id}`)
  },

  reopen(id: number) {
    return http.post<SalesOrderPlanDto>(`salesOrderPlan.reopen?planId=${id}`)
  },

  saveMaterials(planId: number, materials: SalesOrderMaterialDto[]) {
    return http.post<SalesOrderMaterialDto[]>(`salesOrderPlan.saveMaterials?planId=${planId}`, materials)
  },

  deleteMaterials(materialIds: number[]) {
    return http.post(`salesOrderPlan.deleteMaterials`, materialIds)
  },

  submitMaterial(materialId: number) {
    return http.post<SalesOrderMaterialDto>(`salesOrderPlan.submitMaterial?materialId=${materialId}`)
  },

  revokeMaterial(materialId: number) {
    return http.post<SalesOrderMaterialDto>(`salesOrderPlan.revokeMaterial?materialId=${materialId}`)
  },

  saveBudgets(planId: number, commands: BudgetSaveCommand[]) {
    return http.post(`salesOrderPlan.saveBudgets?planId=${planId}`, commands);
  },

  submitBudgets(planId: number) {
    return http.post(`salesOrderPlan.submitBudgets?planId=${planId}`);
  },

  submitMaterialPlan(planId: number) {
    return http.post(`salesOrderPlan.submitMaterialPlan?planId=${planId}`);
  },

  listMaterialPlan(planId: number) {
    return http.get<MaterialPlanDto[]>(`salesOrderPlan.listMaterialPlan?planId=${planId}`);
  },

  listMaterialPlanV2(planId: number) {
    return http.get<MaterialPlanDtoV2[]>(`salesOrderPlan.listMaterialPlanV2?planId=${planId}`);
  }
};

export default salesOrderPlanApi;
