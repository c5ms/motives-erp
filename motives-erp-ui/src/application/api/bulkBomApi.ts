import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { BulkOrderDto } from "@/application/model/dto/BulkOrderDto"
import type { BulkBomQuery } from "@/application/model/query/BulkBomQuery"
import type { BulkBomDto } from "@/application/model/dto/BulkBomDto"
import type { BulkBomGroupDto } from "@/application/model/dto/BulkBomGroupDto"
import type { BudgetSaveCommand } from "@/application/model/command/BudgetSaveCommand";
import type { MaterialRequestDto } from "@/application/model/dto/MaterialRequestDto"

const bulkBomApi = {
  query(params: BulkBomQuery, page: PageQuery) {
    return http.get<PageResult<BulkBomDto>>('bulkBom.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<BulkBomDto>(`bulkBom.getById?id=${id}`)
  },

  save(dto: BulkBomDto) {
    return http.post<BulkBomDto>('bulkBom.save', dto)
  },

  delete(id: number) {
    return http.post(`bulkBom.delete?id=${id}`)
  },

  addOrders(planId: number, orderIds: number[]) {
    return http.post<BulkBomDto>(`bulkBom.addOrders?planId=${planId}`, orderIds)
  },

  removeOrders(planId: number, orderIds: number[]) {
    return http.post<BulkBomDto>(`bulkBom.removeOrders?planId=${planId}`, orderIds)
  },

  listAvailableOrders(planId: number) {
    return http.get<BulkOrderDto[]>(`bulkBom.listAvailableOrders?planId=${planId}`)
  },

  listBoundOrders(planId: number) {
    return http.get<BulkOrderDto[]>(`bulkBom.listBoundOrders?planId=${planId}`)
  },

  submit(id: number) {
    return http.post<BulkBomDto>(`bulkBom.submit?planId=${id}`)
  },

  close(id: number) {
    return http.post<BulkBomDto>(`bulkBom.close?planId=${id}`)
  },

  reopen(id: number) {
    return http.post<BulkBomDto>(`bulkBom.reopen?planId=${id}`)
  },

  submitMaterials(planId: number) {
    return http.post(`bulkBom.submitMaterials?planId=${planId}`);
  },

  listMaterialPlan(planId: number) {
    return http.get<MaterialRequestDto[]>(`bulkBom.listMaterialRequest?planId=${planId}`);
  },

  createBom(planId: number) {
    return http.post<BulkBomGroupDto>(`bulkBom.createBom?planId=${planId}`);
  },

  saveBom(dto: BulkBomGroupDto) {
    return http.post<BulkBomGroupDto>('bulkBom.saveBom', dto);
  },

  deleteBom(bomId: number) {
    return http.post(`bulkBom.deleteBom?bomId=${bomId}`);
  }
};

export default bulkBomApi;
