import client from "@/framework/util/apiClient.ts";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto"
import type { BulkShipmentQuery } from "@/application/model/query/BulkShipmentQuery"
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const bulkShipmentApi = {
  save(dto: BulkShipmentDto) {
    return client.post<BulkShipmentDto>("bulkShipment.save", dto);
  },

  getById(id: number) {
    return client.get<BulkShipmentDto>(`bulkShipment.getById?id=${id}`);
  },

  query(query: BulkShipmentQuery, page: PageQuery) {
    return client.get<PageResult<BulkShipmentDto>>("bulkShipment.query", {...query, ...page});
  },

  listAllSchedulesForTree() {
    return client.get<ProductionScheduleDto[]>("bulkShipment.listAllSchedulesForTree");
  },

  listSchedulesForCreate(params?: { customerId?: number}) {
    return client.get<ProductionScheduleDto[]>("bulkShipment.listSchedulesForCreate", params);
  },

  delete(id: number) {
    return client.post<void>(`bulkShipment.delete?id=${id}`);
  },

};

export default bulkShipmentApi;
