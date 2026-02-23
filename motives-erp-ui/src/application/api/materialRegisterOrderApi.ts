import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { MaterialRegisterOrderQuery } from "@/application/model/query/MaterialRegisterOrderQuery";
import type { MaterialRegisterOrderDto } from "@/application/model/dto/MaterialRegisterOrderDto";

const materialRegisterOrderApi = {
  query(params: MaterialRegisterOrderQuery, page: PageQuery) {
    return http.get<PageResult<MaterialRegisterOrderDto>>("materialRegisterOrder.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<MaterialRegisterOrderDto>(`materialRegisterOrder.getById?id=${id}`);
  },

  save(dto: MaterialRegisterOrderDto) {
    return http.post<MaterialRegisterOrderDto>("materialRegisterOrder.save", dto);
  },

  delete(id: number) {
    return http.post(`materialRegisterOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<MaterialRegisterOrderDto>(`materialRegisterOrder.submit?id=${id}`);
  },
};

export default materialRegisterOrderApi;
