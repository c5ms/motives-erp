import client from "@/framework/util/apiClient.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";
import type { OtherFeeDto } from "@/application/model/dto/OtherFeeDto.ts";
import type { OtherFeeSimpleDto } from "@/application/model/dto/OtherFeeSimpleDto.ts";

export interface OtherFeeQuery {
  no?: string;
  feeType?: string;
  status?: string;
  payeeType?: string;
  payerCompanyId?: number;
  supplierId?: number;
  factoryId?: number;
  customerId?: number;
  forwarderId?: number;
  thirdPartyCompanyId?: number;
  userId?: number;
  deptId?: number;
  bulkOrderId?: number;
}

const otherFeeApi = {
  query(params: OtherFeeQuery, page: PageQuery) {
    return client.get<PageResult<OtherFeeDto>>("otherFee.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<OtherFeeDto>(`billFee.getById?id=${id}`);
  },

  save(data: OtherFeeDto) {
    return client.post<OtherFeeDto>("otherFee.save", data);
  },

  delete(id: number) {
    return client.post(`billFee.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<OtherFeeDto>(`billFee.submit?id=${id}`);
  },

  listAvailableForCost() {
    return client.get<OtherFeeSimpleDto[]>('otherFee.listAvailableForCost');
  },
};

export default otherFeeApi;

