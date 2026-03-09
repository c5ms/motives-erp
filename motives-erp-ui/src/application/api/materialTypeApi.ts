import client from "@/framework/util/apiClient.ts";
import type { MaterialTypeDto } from "@/application/model/dto/MaterialTypeDto";

const materialTypeApi = {
  listAll() {
    return client.get<MaterialTypeDto[]>("materialType.listAll");
  },

  getById(id: number) {
    return client.get<MaterialTypeDto>(`materialType.getById?id=${id}`);
  },

  save(materialType: MaterialTypeDto) {
    return client.post<MaterialTypeDto>("materialType.save", materialType);
  },

  delete(id: number) {
    return client.post(`materialType.delete?id=${id}`);
  },
};

export default materialTypeApi;
