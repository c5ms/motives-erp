import client from '@/framework/util/apiClient.ts';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto.ts';
import type { ProductionMaterialRequestQuery } from '@/application/model/query/ProductionMaterialRequestQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const productionMaterialRequestApi = {
  query(params: ProductionMaterialRequestQuery, page: PageQuery) {
    return client.get<PageResult<ProductionMaterialRequestDto>>('productionMaterialRequest.query', { ...params, ...page });
  },

  markReady(id: number, isReady: boolean) {
    return client.post<ProductionMaterialRequestDto>(`productionMaterialRequest.markReady?id=${id}&isReady=${isReady}`);
  },
};

export default productionMaterialRequestApi;
