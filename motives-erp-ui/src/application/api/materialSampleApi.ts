import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { MaterialSampleOrderQuery } from "@/application/model/query/MaterialSampleOrderQuery"
import type { MaterialSampleOrderDto } from "@/application/model/dto/MaterialSampleOrderDto"
import type { MaterialDevOrderItemDto } from "@/application/model/dto/MaterialDevOrderItemDto"

const materialSampleApi = {
  query(params: MaterialSampleOrderQuery, page: PageQuery) {
    return http.get<PageResult<MaterialSampleOrderDto>>("materialSampleOrder.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<MaterialSampleOrderDto>(`materialSampleOrder.getById?id=${id}`);
  },

  getByNo(no: string) {
    return http.get<MaterialSampleOrderDto>(`materialSampleOrder.getByNo?no=${encodeURIComponent(no)}`);
  },

  save(dto: MaterialSampleOrderDto) {
    return http.post<MaterialSampleOrderDto>("materialSampleOrder.save", dto);
  },

  delete(id: number) {
    return http.post<void>(`materialSampleOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<MaterialSampleOrderDto>(`materialSampleOrder.submit?id=${id}`);
  },

  startProcess(id: number) {
    return http.post<MaterialSampleOrderDto>(`materialSampleOrder.start?id=${id}`);
  },

  completeProcess(id: number) {
    return http.post<MaterialSampleOrderDto>(`materialSampleOrder.complete?id=${id}`);
  },

  saveItems(orderId: number, items: MaterialDevOrderItemDto[]) {
    return http.post<MaterialDevOrderItemDto[]>(`materialSampleOrder.saveItems?orderId=${orderId}`, items);
  },

  deleteItems(orderId: number, itemIds: number[]) {
    return http.post<void>(`materialSampleOrder.deleteItems?orderId=${orderId}`, itemIds);
  },
};

export default materialSampleApi;
