import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type MaterialQuery from "@/application/model/query/MaterialQuery";
import type MaterialDto from "@/application/model/dto/MaterialDto";
import type MaterialPriceDto from "@/application/model/dto/MaterialPriceDto";

const materialApi = {
  query(params: MaterialQuery, page: PageQuery) {
    return http.get<PageResult<MaterialDto>>("material.query", {...params, ...page});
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

  list(params: MaterialQuery, sort?: any) {
    return http.get<MaterialDto[]>("material.list", {...params, ...sort});
  },

  createPrice(price: MaterialPriceDto) {
    return http.post<MaterialPriceDto>("material.createPrice", price);
  },

  deletePrice(priceId: number) {
    return http.post(`material.deletePrice?priceId=${priceId}`);
  },

  enablePrice(priceId: number) {
    return http.post<MaterialPriceDto>(`material.enablePrice?priceId=${priceId}`);
  },

  disablePrice(priceId: number) {
    return http.post<MaterialPriceDto>(`material.disablePrice?priceId=${priceId}`);
  }
};

export default materialApi;

