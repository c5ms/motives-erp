import client from "@/framework/util/apiClient.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";
import type { BillFeeDto } from "@/application/model/dto/BillFeeDto.ts";
import type {MaterialPurchaseFeeDto} from "@/application/model/dto/MaterialPurchaseFeeDto.ts";

export interface BillFeeQuery {
  no?: string;
  companyId?: number;
  supplierId?: number;
  userId?: number;
  deptId?: number;
}

const billFeeApi = {
  query(params: BillFeeQuery, page: PageQuery) {
    return client.get<PageResult<BillFeeDto>>("billFee.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<BillFeeDto>(`billFee.getById?id=${id}`);
  },

  save(data: BillFeeDto) {
    return client.post<BillFeeDto>("billFee.save", data);
  },

  delete(id: number) {
    return client.post(`billFee.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<BillFeeDto>(`billFee.submit?id=${id}`);
  },
  listMaterialPurchaseFees(bulkOrderId: number) {
    return client.get<MaterialPurchaseFeeDto[]>(`MaterialPurchaseContract.listMaterialPurchaseFees?bulkOrderId=${bulkOrderId}`)
  },
};

export default billFeeApi;

