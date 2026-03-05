import client from "@/framework/util/apiClient.ts";
import type { CusExpRequestDto } from "@/application/model/dto/CusExpRequestDto"
import type { CusExpRequestQuery } from "@/application/model/query/CusExpRequestQuery"
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const cusExpRequestApi = {
  getById(id: number) {
    return client.get<CusExpRequestDto>(`cusExpRequest.getById?id=${id}`);
  },

  query(query: CusExpRequestQuery, page: PageQuery) {
    return client.get<PageResult<CusExpRequestDto>>("cusExpRequest.query", { ...query, ...page });
  },

  save(dto: CusExpRequestDto) {
    return client.post<CusExpRequestDto>("cusExpRequest.save", dto);
  },

  delete(id: number) {
    return client.post<void>(`cusExpRequest.delete?id=${id}`);
  },

  listBulks(requestId: number) {
    return client.get<BulkShipmentDto[]>(`cusExpRequest.listBulks?requestId=${requestId}`);
  },

  listAvailableBulkShipments(requestId: number) {
    return client.get<BulkShipmentDto[]>(`cusExpRequest.listAvailableBulkShipments?requestId=${requestId}`);
  },

  addBulks(requestId: number, bulkShipmentIds: number[]) {
    return client.post<CusExpRequestDto>(`cusExpRequest.addBulks?requestId=${requestId}`, bulkShipmentIds);
  },

  removeBulk(requestId: number, bulkShipmentId: number) {
    return client.post<CusExpRequestDto>(`cusExpRequest.removeBulk?requestId=${requestId}&bulkShipmentId=${bulkShipmentId}`);
  },

  submit(requestId: number) {
    return client.post<CusExpRequestDto>(`cusExpRequest.submit?requestId=${requestId}`);
  },

  revoke(requestId: number) {
    return client.post<CusExpRequestDto>(`cusExpRequest.revoke?requestId=${requestId}`);
  },
};

export default cusExpRequestApi;
