import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type SupplierV2Query from "@/application/model/query/SupplierV2Query";
import type SupplierV2Dto from "@/application/model/dto/SupplierV2Dto";

const supplierV2Api = {
  query(params: SupplierV2Query, page: PageQuery) {
    return http.get<PageResult<SupplierV2Dto>>('supplierV2.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<SupplierV2Dto>(`supplierV2.getById?id=${id}`)
  },

  save(supplier: SupplierV2Dto) {
    return http.post<SupplierV2Dto>('supplierV2.save', supplier)
  },

  delete(id: number) {
    return http.post(`supplierV2.delete?id=${id}`)
  },

  disable(id: number) {
    return http.post<SupplierV2Dto>(`supplierV2.disable?id=${id}`)
  },

  enable(id: number) {
    return http.post<SupplierV2Dto>(`supplierV2.enable?id=${id}`)
  },

  submit(id: number) {
    return http.post<SupplierV2Dto>(`supplierV2.submit?id=${id}`)
  },

  list(params: SupplierV2Query) {
    return http.get<SupplierV2Dto[]>("supplierV2.list", params);
  }
};

export default supplierV2Api;
