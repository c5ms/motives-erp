import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { InventoryQuery } from "@/application/model/query/InventoryQuery"
import type { InventoryDto } from "@/application/model/dto/InventoryDto"
import type { InventoryLogDto } from "@/application/model/dto/InventoryLogDto"

const inventoryApi = {
  queryMaterial(params: InventoryQuery, page: PageQuery) {
    return http.get<PageResult<InventoryDto>>("inventory.queryMaterial", {...params, ...page});
  },

  getById(id: number) {
    return http.get<InventoryDto>(`inventory.getById?id=${id}`);
  },

  listLogs(inventoryId: number) {
    return http.get<InventoryLogDto[]>(`inventory.listLogs?inventoryId=${inventoryId}`);
  },

  queryInventoryMaterial(params: InventoryQuery, page: PageQuery) {
    const query: Record<string, unknown> = {...params, ...page};
    if (Array.isArray(params.excludeInventoryIds) && params.excludeInventoryIds.length > 0) {
      query.excludeInventoryIds = params.excludeInventoryIds.join(",");
    }
    return http.get<PageResult<InventoryDto>>("inventory.queryInventoryMaterial", query);
  },

  queryGarment(params: InventoryQuery, page: PageQuery) {
    return http.get<PageResult<InventoryDto>>("inventory.queryGarment", {...params, ...page});
  },

  listGarment(params: InventoryQuery, sort?: any) {
    return http.get<InventoryDto[]>("inventory.listGarment", {...params, ...sort});
  },

  querySampleGarment(params: InventoryQuery, page: PageQuery) {
    return http.get<PageResult<InventoryDto>>("inventory.querySampleGarment", {...params, ...page});
  },

  setLocked(id: number, locked: boolean) {
    return http.post<InventoryDto>(`inventory.setLocked?id=${id}&locked=${locked}`);
  },

  setShared(id: number, shared: boolean) {
    return http.post<InventoryDto>(`inventory.setShared?id=${id}&shared=${shared}`);
  }
};

export default inventoryApi;

