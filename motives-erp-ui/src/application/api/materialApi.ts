import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { MaterialQuery } from "@/application/model/query/MaterialQuery";
import type { MaterialDto } from "@/application/model/dto/MaterialDto";

export interface MaterialSimilarQuery {
  supplierId?: number;
  supplierArticle?: string;
  customerArticle?: string;
  internalArticle?: string;
}

const materialApi = {
  query(params: MaterialQuery, page: PageQuery) {
    return http.get<PageResult<MaterialDto>>("material.query", {...params, ...page});
  },

  search(keyword: string, category?: string, supplierId?: number, customerId?: number) {
    return http.get<PageResult<MaterialDto>>("material.search", {keyword: keyword || "", category, supplierId, customerId});
  },

  listSimilar(params: MaterialSimilarQuery) {
    return http.get<MaterialDto[]>("material.listSimilar", params);
  },

  getById(id: number) {
    return http.get<MaterialDto>(`material.getById?id=${id}`);
  },

  save(material: MaterialDto) {
    return http.post<MaterialDto>("material.save", material);
  },

  delete(id: number) {
    return http.post(`material.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<MaterialDto>(`material.submit?id=${id}`);
  },

  enable(id: number) {
    return http.post<MaterialDto>(`material.enable?id=${id}`);
  },

  disable(id: number) {
    return http.post<MaterialDto>(`material.disable?id=${id}`);
  },

};

export default materialApi;

