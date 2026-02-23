import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type { SupplierQuery } from "@/application/model/query/SupplierQuery";
import type { SupplierDto } from "@/application/model/dto/SupplierDto";

const supplierApi = {
  query(params: SupplierQuery, page: PageQuery) {
    return http.get<PageResult<SupplierDto>>('supplier.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<SupplierDto>(`supplier.getById?id=${id}`)
  },

  save(supplier: SupplierDto) {
    return http.post<SupplierDto>('supplier.save', supplier)
  },

  delete(id: number) {
    return http.post(`supplier.delete?id=${id}`)
  },

  disable(id: number) {
    return http.post<SupplierDto>(`supplier.disable?id=${id}`)
  },

  enable(id: number) {
    return http.post<SupplierDto>(`supplier.enable?id=${id}`)
  },

  submit(id: number) {
    return http.post<SupplierDto>(`supplier.submit?id=${id}`)
  },

  search(keyword: string) {
    return http.get<PageResult<SupplierDto>>('supplier.search', { keyword: keyword || '' })
  },

};

export default supplierApi;

