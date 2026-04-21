import client from '@/framework/util/apiClient.ts';
import type { WarehouseQuery } from '@/application/model/query/WarehouseQuery';
import type { WarehouseDto } from '@/application/model/dto/WarehouseDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const warehouseApi = {
  query(params: WarehouseQuery, page: PageQuery) {
    return client.get<PageResult<WarehouseDto>>('warehouse.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<WarehouseDto>(`warehouse.getById?id=${id}`);
  },

  save(warehouse: WarehouseDto) {
    return client.post<WarehouseDto>('warehouse.save', warehouse);
  },

  delete(id: number) {
    return client.post(`warehouse.delete?id=${id}`);
  },

  disable(id: number) {
    return client.post<WarehouseDto>(`warehouse.disable?id=${id}`);
  },

  enable(id: number) {
    return client.post<WarehouseDto>(`warehouse.enable?id=${id}`);
  },

  submit(id: number) {
    return client.post<WarehouseDto>(`warehouse.submit?id=${id}`);
  },

  list(params: WarehouseQuery) {
    return client.get<WarehouseDto[]>('warehouse.list', params);
  },
};

export default warehouseApi;
