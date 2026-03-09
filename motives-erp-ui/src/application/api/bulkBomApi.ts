import client from "@/framework/util/apiClient.ts";
import type { BulkOrderDto } from "@/application/model/dto/BulkOrderDto"
import type { BulkBomQuery } from "@/application/model/query/BulkBomQuery"
import type { BulkBomDto } from "@/application/model/dto/BulkBomDto"
import type { BulkBomGroupDto } from "@/application/model/dto/BulkBomGroupDto"
import type { MaterialRequestDto } from "@/application/model/dto/MaterialRequestDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const bulkBomApi = {
  query(params: BulkBomQuery, page: PageQuery) {
    return client.get<PageResult<BulkBomDto>>('bulkBom.query', {...params, ...page})
  },

  getById(id: number) {
    return client.get<BulkBomDto>(`bulkBom.getById?id=${id}`)
  },

  save(dto: BulkBomDto) {
    return client.post<BulkBomDto>('bulkBom.save', dto)
  },

  delete(id: number) {
    return client.post(`bulkBom.delete?id=${id}`)
  },

  addOrders(planId: number, orderIds: number[]) {
    return client.post<BulkBomDto>(`bulkBom.addOrders?planId=${planId}`, orderIds)
  },

  removeOrders(planId: number, orderIds: number[]) {
    return client.post<BulkBomDto>(`bulkBom.removeOrders?planId=${planId}`, orderIds)
  },

  listAvailableOrders(planId: number) {
    return client.get<BulkOrderDto[]>(`bulkBom.listAvailableOrders?planId=${planId}`)
  },

  listBoundOrders(planId: number) {
    return client.get<BulkOrderDto[]>(`bulkBom.listBoundOrders?planId=${planId}`)
  },

  submit(id: number) {
    return client.post<BulkBomDto>(`bulkBom.submit?planId=${id}`)
  },

  close(id: number) {
    return client.post<BulkBomDto>(`bulkBom.close?planId=${id}`)
  },

  reopen(id: number) {
    return client.post<BulkBomDto>(`bulkBom.reopen?planId=${id}`)
  },

  listMaterialPlan(planId: number) {
    return client.get<MaterialRequestDto[]>(`bulkBom.listMaterialRequest?planId=${planId}`);
  },

  createBom(planId: number) {
    return client.post<BulkBomGroupDto>(`bulkBom.createBom?planId=${planId}`);
  },

  saveBom(dto: BulkBomGroupDto) {
    return client.post<BulkBomGroupDto>('bulkBom.saveBom', dto);
  },

  deleteBom(bomId: number) {
    return client.post(`bulkBom.deleteBom?bomId=${bomId}`);
  }
};

export default bulkBomApi;
