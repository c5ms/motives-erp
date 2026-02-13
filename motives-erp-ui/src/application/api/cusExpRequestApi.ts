import http from "@/application/common/http.ts";
import type CusExpRequestDto from "@/application/model/dto/CusExpRequestDto.ts";
import type CusExpRequestQuery from "@/application/model/query/CusExpRequestQuery.ts";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";

const cusExpRequestApi = {
  getById(id: number) {
    return http.get<CusExpRequestDto>(`cusExpRequest.getById?id=${id}`);
  },

  query(query: CusExpRequestQuery, page: PageQuery) {
    return http.get<PageResult<CusExpRequestDto>>("cusExpRequest.query", { ...query, ...page });
  },

  save(dto: CusExpRequestDto) {
    return http.post<CusExpRequestDto>("cusExpRequest.save", dto);
  },

  delete(id: number) {
    return http.post<void>(`cusExpRequest.delete?id=${id}`);
  },

  listBulks(requestId: number) {
    return http.get<BulkShipmentDto[]>(`cusExpRequest.listBulks?requestId=${requestId}`);
  },

  listAvailableBulkShipments(requestId: number) {
    return http.get<BulkShipmentDto[]>(`cusExpRequest.listAvailableBulkShipments?requestId=${requestId}`);
  },

  addBulks(requestId: number, bulkShipmentIds: number[]) {
    return http.post<CusExpRequestDto>(`cusExpRequest.addBulks?requestId=${requestId}`, bulkShipmentIds);
  },

  removeBulk(requestId: number, bulkShipmentId: number) {
    return http.post<CusExpRequestDto>(`cusExpRequest.removeBulk?requestId=${requestId}&bulkShipmentId=${bulkShipmentId}`);
  },

  submit(requestId: number) {
    return http.post<CusExpRequestDto>(`cusExpRequest.submit?requestId=${requestId}`);
  },

  revoke(requestId: number) {
    return http.post<CusExpRequestDto>(`cusExpRequest.revoke?requestId=${requestId}`);
  },
};

export default cusExpRequestApi;
