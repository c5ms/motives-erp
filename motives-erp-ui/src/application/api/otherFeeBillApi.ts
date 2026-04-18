import client from "@/framework/util/apiClient.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";
import type { OtherFeeBillDto } from "@/application/model/dto/OtherFeeBillDto.ts";

export interface OtherFeeBillQuery {
  no?: string;
  payerCompanyId?: number;
  supplierId?: number;
  userId?: number;
  deptId?: number;
  bulkOrderId?: number;
}

const otherFeeBillApi = {
  query(params: OtherFeeBillQuery, page: PageQuery) {
    return client.get<PageResult<OtherFeeBillDto>>("billFee.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<OtherFeeBillDto>(`billFee.getById?id=${id}`);
  },

  save(data: OtherFeeBillDto) {
    return client.post<OtherFeeBillDto>("billFee.save", data);
  },

  delete(id: number) {
    return client.post(`billFee.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<OtherFeeBillDto>(`billFee.submit?id=${id}`);
  },
};

export default otherFeeBillApi;

