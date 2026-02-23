import http from "@/application/common/http.ts";
import type { MaterialTypeDto } from "@/application/model/dto/MaterialTypeDto";

const materialTypeApi = {
  listAll() {
    return http.get<MaterialTypeDto[]>("materialType.listAll");
  },

  getById(id: number) {
    return http.get<MaterialTypeDto>(`materialType.getById?id=${id}`);
  },

  save(materialType: MaterialTypeDto) {
    return http.post<MaterialTypeDto>("materialType.save", materialType);
  },

  delete(id: number) {
    return http.post(`materialType.delete?id=${id}`);
  },
};

export default materialTypeApi;
