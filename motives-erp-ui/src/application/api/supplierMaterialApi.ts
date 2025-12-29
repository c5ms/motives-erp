import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type SupplierMaterialQuery from "@/application/model/query/SupplierMaterialQuery.ts";
import type SupplierMaterialDto from "@/application/model/dto/SupplierMaterialDto.ts";

const supplierMaterialApi = {
  query(params: SupplierMaterialQuery, page: PageQuery) {
    return http.get<PageResult<SupplierMaterialDto>>('supplierMaterial.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<SupplierMaterialDto>(`supplierMaterial.getById?id=${id}`)
  },

  save(supplierMaterial: SupplierMaterialDto) {
    return http.post<SupplierMaterialDto>('supplierMaterial.save', supplierMaterial)
  },

  delete(id: number) {
    return http.post(`supplierMaterial.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<SupplierMaterialDto>(`supplierMaterial.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<SupplierMaterialDto>(`supplierMaterial.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<SupplierMaterialDto>(`supplierMaterial.disable?id=${id}`)
  },

  list(params: SupplierMaterialQuery) {
    return http.get<SupplierMaterialDto[]>('supplierMaterial.list', params)
  },

  createPrice(price: any) {
    return http.post<any>('supplierMaterial.createPrice', price)
  },

  deletePrice(priceId: number) {
    return http.post(`supplierMaterial.deletePrice?priceId=${priceId}`)
  },

  enablePrice(priceId: number) {
    return http.post<any>(`supplierMaterial.enablePrice?priceId=${priceId}`)
  },

  disablePrice(priceId: number) {
    return http.post<any>(`supplierMaterial.disablePrice?priceId=${priceId}`)
  }
};

export default supplierMaterialApi;
