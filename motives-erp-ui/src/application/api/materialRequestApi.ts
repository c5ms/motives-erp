import client from '@/framework/util/apiClient.ts';
import type { MaterialRequestQuery } from '@/application/model/query/MaterialRequestQuery';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialRequestApi = {
  query(params: MaterialRequestQuery, page: PageQuery) {
    return client.get<PageResult<MaterialRequestDto>>('materialRequest.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<MaterialRequestDto>(`materialRequest.getById?id=${id}`);
  },
  getReceiveFactories(id: number) {
    return client.get<FactoryDto[]>(`materialRequest.getReceiveFactories?id=${id}`);
  },
  listReceiptItems(id: number) {
    return client.get<MaterialBatchDto[]>(`materialRequest.listReceiptItems?id=${id}`);
  },
  listTransferSchedules(id: number) {
    return client.get<MaterialTransferScheduleDto[]>(`materialRequest.listTransferSchedules?id=${id}`);
  },
  markReady(id: number) {
    return client.post(`materialRequest.markReady?id=${id}`);
  },
};

export default materialRequestApi;
