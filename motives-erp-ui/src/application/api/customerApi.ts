import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type CustomerQuery from "@/application/model/query/CustomerQuery";
import type CustomerDto from "@/application/model/dto/CustomerDto";

const customerApi = {
  query(params: CustomerQuery, page: PageQuery) {
    return http.get<PageResult<CustomerDto>>("customer.query", {...params, ...page});
  },

  getById(id: number) {
    return http.get<CustomerDto>(`customer.getById?id=${id}`);
  },

  search(keyword: string) {
    return http.get<PageResult<CustomerDto>>("customer.search", { keyword: keyword || "" });
  },

  save(customer: CustomerDto) {
    return http.post<CustomerDto>("customer.save", customer);
  },

  delete(id: number) {
    return http.post(`customer.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<CustomerDto>(`customer.submit?id=${id}`);
  },

  enable(id: number) {
    return http.post<CustomerDto>(`customer.enable?id=${id}`);
  },

  disable(id: number) {
    return http.post<CustomerDto>(`customer.disable?id=${id}`);
  },

  list(params: CustomerQuery) {
    return http.get<CustomerDto[]>("customer.list", params);
  }
};

export default customerApi;
