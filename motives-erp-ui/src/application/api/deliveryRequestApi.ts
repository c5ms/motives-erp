import http from "@/application/common/http.ts";
import type DeliveryRequestDto from "@/application/model/dto/DeliveryRequestDto.ts";
import type DeliveryRequestQuery from "@/application/model/query/DeliveryRequestQuery.ts";
import type DeliveryOrderDto from "@/application/model/dto/DeliveryOrderDto.ts";
import type PageQuery from "@/framework/model/PageQuery.ts";
import type PageResult from "@/framework/model/PageResult.ts";

const deliveryRequestApi = {
  getById(id: number) {
    return http.get<DeliveryRequestDto>(`deliveryRequest.getById?id=${id}`);
  },

  query(query: DeliveryRequestQuery, page: PageQuery) {
    return http.get<PageResult<DeliveryRequestDto>>("deliveryRequest.query", {...query, ...page});
  },

  acceptBatch(deliveryRequestIds: number[]) {
    return http.post<DeliveryOrderDto>("deliveryRequest.acceptBatch", deliveryRequestIds);
  },
};

export default deliveryRequestApi;
