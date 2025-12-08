import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import type {SalesOrderExecutionQuery} from "@/application/model/query/SalesOrderExecutionQuery";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto";
import type {SalesOrderMaterialDto} from "@/application/model/dto/SalesOrderMaterialDto";
import type {BudgetSaveCommand} from "@/application/model/command/BudgetSaveCommand";

const salesOrderExecutionApi = {
  query(params: SalesOrderExecutionQuery, page: PageQuery) {
    return http.get<PageResult<SalesOrderExecutionDto>>('salesOrderExecution.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<SalesOrderExecutionDto>(`salesOrderExecution.getById?id=${id}`)
  },

  save(dto: SalesOrderExecutionDto) {
    return http.post<SalesOrderExecutionDto>('salesOrderExecution.save', dto)
  },

  delete(id: number) {
    return http.post(`salesOrderExecution.delete?id=${id}`)
  },

  addOrders(executionId: number, orderIds: number[]) {
    return http.post<SalesOrderExecutionDto>(`salesOrderExecution.addOrders?executionId=${executionId}`, orderIds)
  },

  removeOrders(executionId: number, orderIds: number[]) {
    return http.post<SalesOrderExecutionDto>(`salesOrderExecution.removeOrders?executionId=${executionId}`, orderIds)
  },

  listAvailableOrders(executionId: number) {
    return http.get<SalesOrderDto[]>(`salesOrderExecution.listAvailableOrders?executionId=${executionId}`)
  },

  listBoundOrders(executionId: number) {
    return http.get<SalesOrderDto[]>(`salesOrderExecution.listBoundOrders?executionId=${executionId}`)
  },

  submit(id: number) {
    return http.post<SalesOrderExecutionDto>(`salesOrderExecution.submit?id=${id}`)
  },

  close(id: number) {
    return http.post<SalesOrderExecutionDto>(`salesOrderExecution.close?id=${id}`)
  },

  saveMaterials(executionId: number, materials: SalesOrderMaterialDto[]) {
    return http.post<SalesOrderMaterialDto[]>(`salesOrderExecution.saveMaterials?executionId=${executionId}`, materials)
  },

  deleteMaterials(executionId: number, materialIds: number[]) {
    return http.post(`salesOrderExecution.deleteMaterials?executionId=${executionId}`, materialIds)
  },

  submitMaterial(materialId: number) {
    return http.post<SalesOrderMaterialDto>(`salesOrderExecution.submitMaterial?materialId=${materialId}`)
  },

  revokeMaterial(materialId: number) {
    return http.post<SalesOrderMaterialDto>(`salesOrderExecution.revokeMaterial?materialId=${materialId}`)
  },

  saveBudgets(executionId: number, commands: BudgetSaveCommand[]) {
    return http.post(`salesOrderExecution.saveBudgets?executionId=${executionId}`, commands);
  },

  submitBudgets(executionId: number) {
    return http.post(`salesOrderExecution.submitBudgets?executionId=${executionId}`);
  },

  calculateMaterialRequirements(executionId: number) {
    return http.post(`salesOrderExecution.calculateMaterialRequirements?executionId=${executionId}`);
  }
};

export default salesOrderExecutionApi;

