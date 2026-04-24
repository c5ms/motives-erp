import client from '@/framework/util/apiClient.ts';
import type { VasBomDto } from '@/application/model/dto/VasBomDto';
import type { VasBomQuery } from '@/application/model/query/VasBomQuery';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import type { VasBomSkuDto } from '@/application/model/dto/VasBomSkuDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export interface VasBomAddItemRequest {
  vasBomId: number;
  skuCode: string;
  materialId: number;
  purpose?: string;
  quantity: number;
  remark?: string;
}

export interface VasBomUpdateItemRequest {
  id: number;
  materialId?: number;
  purpose?: string;
  quantity: number;
  remark?: string;
}

export interface MaterialCalculateResult {
  vasBom: VasBomDto;
  materialRequests: MaterialRequestDto[];
  productionMaterialRequests?: ProductionMaterialRequestDto[];
}

const vasBomApi = {
  query(params: VasBomQuery, page: PageQuery) {
    return client.get<PageResult<VasBomDto>>('vasBom.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<VasBomDto>(`vasBom.getById?id=${id}`);
  },

  create(dto: VasBomDto) {
    return client.post<VasBomDto>('vasBom.create', dto);
  },

  update(dto: VasBomDto) {
    return client.post<VasBomDto>('vasBom.update', dto);
  },

  delete(id: number) {
    return client.post(`vasBom.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<VasBomDto>(`vasBom.submit?id=${id}`);
  },

  listSkus(vasBomId: number) {
    return client.get<VasBomSkuDto[]>(`vasBom.listSkus?vasBomId=${vasBomId}`);
  },

  addItem(req: VasBomAddItemRequest) {
    return client.post<VasBomDto>('vasBom.addItem', req);
  },

  updateItem(req: VasBomUpdateItemRequest) {
    return client.post<VasBomDto>('vasBom.updateItem', req);
  },

  confirmItem(vasBomId: number, itemId: number) {
    return client.post<VasBomDto>(`vasBom.confirmItem?vasBomId=${vasBomId}&itemId=${itemId}`);
  },

  revokeItem(vasBomId: number, itemId: number) {
    return client.post<VasBomDto>(`vasBom.revokeItem?vasBomId=${vasBomId}&itemId=${itemId}`);
  },

  removeItem(vasBomId: number, vasBomItemId: number) {
    return client.post<VasBomDto>('vasBom.removeItem', { vasBomId, vasBomItemId });
  },

  clearSku(vasBomId: number, skuCode: string) {
    return client.post<VasBomDto>('vasBom.clearSku', { vasBomId, skuCode });
  },

  calculateMaterialRequest(vasBomId: number) {
    return client.post<MaterialCalculateResult>(`vasBom.calculateMaterialRequest?vasBomId=${vasBomId}`);
  },

  listMaterialRequests(vasBomId: number) {
    return client.get<MaterialRequestDto[]>(`vasBom.listMaterialRequests?vasBomId=${vasBomId}`);
  },

  addOrders(vasBomId: number, orderIds: number[]) {
    return client.post<VasBomDto>(`vasBom.addOrders?vasBomId=${vasBomId}`, orderIds);
  },

  removeOrders(vasBomId: number, orderIds: number[]) {
    return client.post<VasBomDto>(`vasBom.removeOrders?vasBomId=${vasBomId}`, orderIds);
  },

  listAvailableOrders(vasBomId: number) {
    return client.get<BulkOrderDto[]>(`vasBom.listAvailableOrders?vasBomId=${vasBomId}`);
  },

  listBoundOrders(vasBomId: number) {
    return client.get<BulkOrderDto[]>(`vasBom.listBoundOrders?vasBomId=${vasBomId}`);
  },

  listProductionMaterialRequests(vasBomId: number) {
    return client.get<ProductionMaterialRequestDto[]>(`vasBom.listProductionMaterialRequests?vasBomId=${vasBomId}`);
  },
};

export default vasBomApi;
