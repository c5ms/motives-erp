import http from "@/application/common/http.ts";
import type DeliveryRequestDto from "@/application/model/dto/DeliveryRequestDto.ts";
import type DeliveryRequestQuery from "@/application/model/query/DeliveryRequestQuery.ts";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type PageQuery from "@/framework/model/PageQuery.ts";
import type PageResult from "@/framework/model/PageResult.ts";

const deliveryRequestApi = {
  getById(id: number) {
    return http.get<DeliveryRequestDto>(`deliveryRequest.getById?id=${id}`);
  },

  query(query: DeliveryRequestQuery, page: PageQuery) {
    return http.get<PageResult<DeliveryRequestDto>>("deliveryRequest.query", {...query, ...page});
  },

  save(dto: DeliveryRequestDto) {
    return http.post<DeliveryRequestDto>("deliveryRequest.save", dto);
  },

  addBulks(requestId: number, bulkShipmentIds: number[]) {
    return http.post<DeliveryRequestDto>(`deliveryRequest.addBulks?requestId=${requestId}`, bulkShipmentIds);
  },

  removeBulk(requestId: number, bulkShipmentId: number) {
    return http.post<DeliveryRequestDto>(`deliveryRequest.removeBulk?requestId=${requestId}&bulkShipmentId=${bulkShipmentId}`);
  },

  listBulks(requestId: number) {
    return http.get<BulkShipmentDto[]>(`deliveryRequest.listBulks?requestId=${requestId}`);
  },

  listAvailableBulkShipments(requestId: number) {
    return http.get<BulkShipmentDto[]>(`deliveryRequest.listAvailableBulkShipments?requestId=${requestId}`);
  },

  submit(requestId: number) {
    return http.post<DeliveryRequestDto>(`deliveryRequest.submit?requestId=${requestId}`);
  },

  delete(requestId: number) {
    return http.post<void>(`deliveryRequest.delete?requestId=${requestId}`);
  },

  revoke(requestId: number) {
    return http.post<DeliveryRequestDto>(`deliveryRequest.revoke?requestId=${requestId}`);
  },
};

export default deliveryRequestApi;
