import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialPriceQuery from "@/application/model/query/MaterialPriceQuery";
import type MaterialPriceDto from "@/application/model/dto/MaterialPriceDto";
import type MaterialPriceSaveCommand from "@/application/model/command/MaterialPriceSaveCommand";

const materialPriceApi = {
  query(params: MaterialPriceQuery, page: PageQuery) {
    return http.get<PageResult<MaterialPriceDto>>("materialPrice.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<MaterialPriceDto>(`materialPrice.getById?id=${id}`);
  },

  save(command: MaterialPriceSaveCommand) {
    return http.post<MaterialPriceDto>("materialPrice.save", command);
  },

  submit(id: number) {
    return http.post<MaterialPriceDto>(`materialPrice.submit?id=${id}`);
  },

  delete(id: number) {
    return http.post<void>(`materialPrice.delete?id=${id}`);
  },

  list(params: MaterialPriceQuery, sort?: any) {
    return http.get<MaterialPriceDto[]>("materialPrice.list", {...params, ...sort});
  },
  listByMaterialId(materialId: number) {
    return http.get<MaterialPriceDto[]>(`materialPrice.listByMaterialId?materialId=${materialId}`);
  }
};

export default materialPriceApi;
