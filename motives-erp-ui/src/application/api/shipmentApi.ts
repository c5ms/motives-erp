import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ShipmentQuery from "@/application/model/query/ShipmentQuery";
import type ShipmentDto from "@/application/model/dto/ShipmentDto";

const shipmentApi = {
  query(params: ShipmentQuery, page: PageQuery) {
    return http.get<PageResult<ShipmentDto>>("shipment.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<ShipmentDto>(`shipment.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<ShipmentDto>(`shipment.getByNo?no=${no}`);
  },

  save(shipment: ShipmentDto) {
    return http.post<ShipmentDto>("shipment.save", shipment);
  },

  delete(id: number) {
    return http.post(`shipment.delete?id=${id}`);
  }
};

export default shipmentApi;