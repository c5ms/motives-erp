import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type { WarehouseQuery } from "@/application/model/query/WarehouseQuery";
import type { WarehouseDto } from "@/application/model/dto/WarehouseDto";

const warehouseApi = {
  query(params: WarehouseQuery, page: PageQuery) {
    return http.get<PageResult<WarehouseDto>>('warehouse.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<WarehouseDto>(`warehouse.getById?id=${id}`)
  },

  save(warehouse: WarehouseDto) {
    return http.post<WarehouseDto>('warehouse.save', warehouse)
  },

  delete(id: number) {
    return http.post(`warehouse.delete?id=${id}`)
  },

  disable(id: number) {
    return http.post<WarehouseDto>(`warehouse.disable?id=${id}`)
  },

  enable(id: number) {
    return http.post<WarehouseDto>(`warehouse.enable?id=${id}`)
  },

  submit(id: number) {
    return http.post<WarehouseDto>(`warehouse.submit?id=${id}`)
  },

  list(params: WarehouseQuery) {
    return http.get<WarehouseDto[]>("warehouse.list", params);
  }
};

export default warehouseApi;
