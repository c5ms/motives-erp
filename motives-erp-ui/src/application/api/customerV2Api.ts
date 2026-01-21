import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import type CustomerV2Query from "@/application/model/query/CustomerV2Query";
import type CustomerV2Dto from "@/application/model/dto/CustomerV2Dto";

const customerV2Api = {
  query(params: CustomerV2Query, page: PageQuery) {
    return http.get<PageResult<CustomerV2Dto>>('customerV2.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<CustomerV2Dto>(`customerV2.getById?id=${id}`)
  },

  save(customer: CustomerV2Dto) {
    return http.post<CustomerV2Dto>('customerV2.save', customer)
  },

  delete(id: number) {
    return http.post(`customerV2.delete?id=${id}`)
  },

  disable(id: number) {
    return http.post<CustomerV2Dto>(`customerV2.disable?id=${id}`)
  },

  enable(id: number) {
    return http.post<CustomerV2Dto>(`customerV2.enable?id=${id}`)
  },

  submit(id: number) {
    return http.post<CustomerV2Dto>(`customerV2.submit?id=${id}`)
  },

  list(params: CustomerV2Query) {
    return http.get<CustomerV2Dto[]>("customerV2.list", params);
  }
};

export default customerV2Api;
