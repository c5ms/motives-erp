import http from "@/application/common/http.ts";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type BulkShipmentQuery from "@/application/model/query/BulkShipmentQuery.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

const bulkShipmentApi = {
  save(dto: BulkShipmentDto) {
    return http.post<BulkShipmentDto>("bulkShipment.save", dto);
  },

  getById(id: number) {
    return http.get<BulkShipmentDto>(`bulkShipment.getById?id=${id}`);
  },

  query(query: BulkShipmentQuery, page: PageQuery) {
    return http.get<PageResult<BulkShipmentDto>>("bulkShipment.query", {...query, ...page});
  },

  listSchedulesForCreate(params?: { customerId?: number}) {
    return http.get<ProductionScheduleDto[]>("bulkShipment.listSchedulesForCreate", params);
  },

  delete(id: number) {
    return http.post<void>(`bulkShipment.delete?id=${id}`);
  },

};

export default bulkShipmentApi;
