import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type InventoryQuery from "@/application/model/query/InventoryQuery.ts";
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";
import type InventoryLogDto from "@/application/model/dto/InventoryLogDto.ts";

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

  listMaterial(params: InventoryQuery, sort?: any) {
    return http.get<InventoryDto[]>("inventory.listMaterial", {...params, ...sort});
  },

  queryTransferMaterial(params: InventoryQuery, page: PageQuery) {
    return http.get<PageResult<InventoryDto>>("inventory.queryTransferMaterial", {...params, ...page});
  },

  queryGarment(params: InventoryQuery, page: PageQuery) {
    return http.get<PageResult<InventoryDto>>("inventory.queryGarment", {...params, ...page});
  },

  listGarment(params: InventoryQuery, sort?: any) {
    return http.get<InventoryDto[]>("inventory.listGarment", {...params, ...sort});
  }
};

export default inventoryApi;

