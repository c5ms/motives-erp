import client from "@/framework/util/apiClient.ts";
import type { InventoryQuery } from "@/application/model/query/InventoryQuery"
import type { InventoryDto } from "@/application/model/dto/InventoryDto"
import type { InventoryLogDto } from "@/application/model/dto/InventoryLogDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const inventoryApi = {
  queryMaterial(params: InventoryQuery, page: PageQuery) {
    return client.get<PageResult<InventoryDto>>("inventory.queryMaterial", {...params, ...page});
  },

  getById(id: number) {
    return client.get<InventoryDto>(`inventory.getById?id=${id}`);
  },

  listLogs(inventoryId: number) {
    return client.get<InventoryLogDto[]>(`inventory.listLogs?inventoryId=${inventoryId}`);
  },

  queryInventoryMaterial(params: InventoryQuery, page: PageQuery) {
    const query: Record<string, unknown> = {...params, ...page};
    if (Array.isArray(params.excludeInventoryIds) && params.excludeInventoryIds.length > 0) {
      query.excludeInventoryIds = params.excludeInventoryIds.join(",");
    }
    return client.get<PageResult<InventoryDto>>("inventory.queryInventoryMaterial", query);
  },

  queryGarment(params: InventoryQuery, page: PageQuery) {
    return client.get<PageResult<InventoryDto>>("inventory.queryGarment", {...params, ...page});
  },

  querySampleGarment(params: InventoryQuery, page: PageQuery) {
    return client.get<PageResult<InventoryDto>>("inventory.querySampleGarment", {...params, ...page});
  },

  setLocked(id: number, locked: boolean) {
    return client.post<InventoryDto>(`inventory.setLocked?id=${id}&locked=${locked}`);
  },

  setShared(id: number, shared: boolean) {
    return client.post<InventoryDto>(`inventory.setShared?id=${id}&shared=${shared}`);
  }
};

export default inventoryApi;

