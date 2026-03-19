import client from "@/framework/util/apiClient.ts";
import type { ProductionTransferDto } from "@/application/model/dto/ProductionTransferDto";
import type { ProductionTransferQuery } from "@/application/model/query/ProductionTransferQuery";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const productionTransferApi = {
  getById(id: number) {
    return client.get<ProductionTransferDto>(`productionTransfer.getById?id=${id}`);
  },

  query(query: ProductionTransferQuery, page: PageQuery) {
    return client.get<PageResult<ProductionTransferDto>>("productionTransfer.query", { ...query, ...page });
  },

  save(dto: ProductionTransferDto) {
    return client.post<ProductionTransferDto>("productionTransfer.save", dto);
  },

  submit(id: number) {
    return client.post<ProductionTransferDto>(`productionTransfer.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<ProductionTransferDto>(`productionTransfer.revoke?id=${id}`);
  },

  delete(id: number) {
    return client.post(`productionTransfer.delete?id=${id}`);
  },
};

export default productionTransferApi;
