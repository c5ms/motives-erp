import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

export type MaterialStatus = "DRAFT" | "ENABLED" | "DISABLED";
export type MaterialCategoryType = "FABRIC" | "ACCESSORIES";

export interface MaterialQuery {
  category?: MaterialCategoryType;
  subcategory?: string;
  name?: string;
  status?: MaterialStatus;
}

export interface MaterialDto {
  id?: number;
  version?: number;
  category?: MaterialCategoryType;
  subcategory?: string;
  name?: string;
  unit?: string;
  remark?: string;
  status?: MaterialStatus;
}

export interface MaterialSubcategory {
  subcategory?: string;
  children?: MaterialDto[];
}

export interface MaterialCategory {
  category?: MaterialCategoryType;
  categoryLabel?: string;
  children?: MaterialSubcategory[];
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

  list(params: MaterialQuery, sort?: any) {
    return http.get<MaterialDto[]>("material.list", {...params, ...sort});
  }

  tree(params?: MaterialQuery) {
    return http.get<MaterialCategory[]>("material.tree", params || {});
  }

  toggleStatus(id: number) {
    return http.post<MaterialDto>(`material.toggleStatus?id=${id}`);
  }
}

export default new MaterialApi();

