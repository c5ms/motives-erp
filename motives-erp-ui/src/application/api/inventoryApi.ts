import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type InventoryQuery from "@/application/model/query/InventoryQuery.ts";
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";

const inventoryApi = {
  query(params: InventoryQuery, page: PageQuery) {
    return http.get<PageResult<InventoryDto>>("inventory.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<InventoryDto>(`inventory.getById?id=${id}`);
  },

  list(params: InventoryQuery, sort?: any) {
    return http.get<InventoryDto[]>("inventory.list", {...params, ...sort});
  }
};

export default inventoryApi;

