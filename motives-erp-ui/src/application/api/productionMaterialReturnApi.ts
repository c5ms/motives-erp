import client from '@/framework/util/apiClient.ts';
import type { ProductionMaterialReturnDto } from '@/application/model/dto/ProductionMaterialReturnDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { ProductionMaterialReturnQuery } from '@/application/model/query/ProductionMaterialReturnQuery.ts';
import type { CreateProductionMaterialReturnCommand } from '@/application/model/command/CreateProductionMaterialReturnCommand.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const productionMaterialReturnApi = {
  query(params: ProductionMaterialReturnQuery, page: PageQuery) {
    return client.get<PageResult<ProductionMaterialReturnDto>>('productionMaterialReturn.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<ProductionMaterialReturnDto>(`productionMaterialReturn.getById?id=${id}`);
  },
  getRequests(returnId: number) {
    return client.get<MaterialRequestDto[]>(`productionMaterialReturn.getRequests?returnId=${returnId}`);
  },
  create(command: CreateProductionMaterialReturnCommand) {
    return client.post<ProductionMaterialReturnDto>('productionMaterialReturn.create', command);
  },
  delete(id: number) {
    return client.post(`productionMaterialReturn.delete?id=${id}`);
  },
  updateItems(id: number, itemDtos: MaterialRequestDto[]) {
    return client.post<ProductionMaterialReturnDto>(`productionMaterialReturn.updateItems?id=${id}`, itemDtos);
  },
  submit(id: number) {
    return client.post<ProductionMaterialReturnDto>(`productionMaterialReturn.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<ProductionMaterialReturnDto>(`productionMaterialReturn.revoke?id=${id}`);
  },

  listAvailableSchedulesForMaterialReturn() {
    return client.get<ProductionScheduleDto[]>('productionMaterialReturn.listAvailableSchedules');
  },
};

export default productionMaterialReturnApi;
