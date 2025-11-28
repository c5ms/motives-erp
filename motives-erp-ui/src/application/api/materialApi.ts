import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";


export interface MaterialQuery {
  category?: string;
  subcategory?: string;
  name?: string;
  status?: string;
}

export interface Material {
  id?: number;
  category?: string;
  subcategory?: string;
  name?: string;
  unit?: string;
  remark?: string;
  status?: string;
}


class MaterialApi {

  query(params: MaterialQuery, page: PageQuery) {
    return http.get<PageResult<Material>>("material.query", {...params, ...page});
  }

  getById(id: number) {
    return http.get<Material>(`material.getById?id=${id}`);
  }

  save(material: Material) {
    return http.post<Material>("material.save", material);
  }

  delete(id: number) {
    return http.post(`material.delete?id=${id}`);
  }

  submit(id: number) {
    return http.post<Material>(`material.submit?id=${id}`);
  }

  enable(id: number) {
    return http.post<Material>(`material.enable?id=${id}`);
  }

  disable(id: number) {
    return http.post<Material>(`material.disable?id=${id}`);
  }

  list(params: MaterialQuery, sort?: any) {
    return http.get<Material[]>("material.list", {...params, ...sort});
  }

}

export default new MaterialApi();

