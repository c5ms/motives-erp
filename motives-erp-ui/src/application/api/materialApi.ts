import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";


export interface MaterialQuery {
  category?: string;
  subcategory?: string;
  name?: string;
  status?: string;
}

export interface MaterialDto {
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
    return http.get<PageResult<MaterialDto>>("material.query", {...params, ...page});
  }

  getById(id: number) {
    return http.get<MaterialDto>(`material.getById?id=${id}`);
  }

  save(material: MaterialDto) {
    return http.post<MaterialDto>("material.save", material);
  }

  delete(id: number) {
    return http.post(`material.delete?id=${id}`);
  }

  submit(id: number) {
    return http.post<MaterialDto>(`material.submit?id=${id}`);
  }

  enable(id: number) {
    return http.post<MaterialDto>(`material.enable?id=${id}`);
  }

  disable(id: number) {
    return http.post<MaterialDto>(`material.disable?id=${id}`);
  }

  list(params: MaterialQuery, sort?: any) {
    return http.get<MaterialDto[]>("material.list", {...params, ...sort});
  }

}

export default new MaterialApi();

