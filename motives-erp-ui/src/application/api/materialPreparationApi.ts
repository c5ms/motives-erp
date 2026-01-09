import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialPreparationQuery from "@/application/model/query/MaterialPreparationQuery.ts";
import type MaterialPreparationDto from "@/application/model/dto/MaterialPreparationDto.ts";
import type MaterialPreparationItemDto from "@/application/model/dto/MaterialPreparationItemDto.ts";

const materialPreparationApi = {
  query(params: MaterialPreparationQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPreparationDto>>("materialPreparation.query", {...params, ...page});
  },
  getById(id: number) {
    return http.get<MaterialPreparationDto>(`materialPreparation.getById?id=${id}`);
  },
  getByNo(no: string) {
    return http.get<MaterialPreparationDto>(`materialPreparation.getByNo?no=${no}`);
  },
  save(dto: MaterialPreparationDto) {
    return http.post<MaterialPreparationDto>("materialPreparation.save", dto);
  },
  delete(id: number) {
    return http.post<void>(`materialPreparation.delete?id=${id}`);
  },
  submit(id: number) {
    return http.post<MaterialPreparationDto>(`materialPreparation.submit?id=${id}`);
  },
  revoke(id: number) {
    return http.post<MaterialPreparationDto>(`materialPreparation.revoke?id=${id}`);
  },
  saveItem(orderId: number, item: MaterialPreparationItemDto) {
    return http.post<MaterialPreparationItemDto>(`materialPreparation.saveItem?orderId=${orderId}`, item);
  },
  deleteItem(orderId: number, itemId: number) {
    return http.post<void>(`materialPreparation.deleteItem?orderId=${orderId}&itemId=${itemId}`);
  }
};

export default materialPreparationApi;


