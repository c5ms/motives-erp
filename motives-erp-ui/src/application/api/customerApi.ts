import client from "@/framework/util/apiClient.ts";
import type { CustomerQuery } from "@/application/model/query/CustomerQuery";
import type { CustomerDto } from "@/application/model/dto/CustomerDto";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const customerApi = {
  query(params: CustomerQuery, page: PageQuery) {
    return client.get<PageResult<CustomerDto>>("customer.query", {...params, ...page});
  },

  getById(id: number) {
    return client.get<CustomerDto>(`customer.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<CustomerDto>>("customer.search", { keyword: keyword || "" });
  },

  save(customer: CustomerDto) {
    return client.post<CustomerDto>("customer.save", customer);
  },

  delete(id: number) {
    return client.post(`customer.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<CustomerDto>(`customer.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<CustomerDto>(`customer.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<CustomerDto>(`customer.disable?id=${id}`);
  },
};

export default customerApi;
