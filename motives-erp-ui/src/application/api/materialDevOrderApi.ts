import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type MaterialDevOrderQuery from "@/application/model/query/MaterialDevOrderQuery.ts";
import type MaterialDevOrderDto from "@/application/model/dto/MaterialDevOrderDto.ts";
import type MaterialDevOrderItemDto from "@/application/model/dto/MaterialDevOrderItemDto.ts";

const materialDevOrderApi = {
  query(params: MaterialDevOrderQuery, page: PageQuery) {
    return http.get<PageResult<MaterialDevOrderDto>>("materialDevOrder.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<MaterialDevOrderDto>(`materialDevOrder.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<MaterialDevOrderDto>(`materialDevOrder.getByNo?no=${encodeURIComponent(no)}`);
  },

  save(dto: MaterialDevOrderDto) {
    return http.post<MaterialDevOrderDto>("materialDevOrder.save", dto);
  },

  delete(id: number) {
    return http.post<void>(`materialDevOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<MaterialDevOrderDto>(`materialDevOrder.submit?id=${id}`);
  },

  startProcess(id: number) {
    return http.post<MaterialDevOrderDto>(`materialDevOrder.start?id=${id}`);
  },

  completeProcess(id: number) {
    return http.post<MaterialDevOrderDto>(`materialDevOrder.complete?id=${id}`);
  },

  saveItems(orderId: number, items: MaterialDevOrderItemDto[]) {
    return http.post<MaterialDevOrderItemDto[]>(`materialDevOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return http.post<void>(`materialDevOrder.deleteItems?orderId=${orderId}`, itemIds);
  },
};

export default materialDevOrderApi;
