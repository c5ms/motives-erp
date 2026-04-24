import client from '@/framework/util/apiClient.ts';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto.ts';
import type { MaterialPurchaseReceiptItemDto } from '@/application/model/dto/MaterialPurchaseReceiptItemDto.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto.ts';
import type { ProductionMaterialRequestQuery } from '@/application/model/query/ProductionMaterialRequestQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const productionMaterialRequestApi = {
  query(params: ProductionMaterialRequestQuery, page: PageQuery) {
    return client.get<PageResult<ProductionMaterialRequestDto>>('productionMaterialRequest.query', { ...params, ...page });
  },

  markReady(id: number, isReady: boolean) {
    return client.post<ProductionMaterialRequestDto>(`productionMaterialRequest.markReady?id=${id}&isReady=${isReady}`);
  },

  listReceiptItems(id: number) {
    return client.get<MaterialPurchaseReceiptItemDto[]>('productionMaterialRequest.listReceiptItems', { id });
  },

  listTransferSchedules(id: number) {
    return client.get<MaterialTransferScheduleDto[]>('productionMaterialRequest.listTransferSchedules', { id });
  },
};

export default productionMaterialRequestApi;
