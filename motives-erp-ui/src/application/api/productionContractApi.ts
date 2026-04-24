import client from '@/framework/util/apiClient.ts';
import type { ProductionContractQuery } from '@/application/model/query/ProductionContractQuery';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import type { ProductionContractFeeDto } from '@/application/model/dto/ProductionContractFeeDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';

const productionContractApi = {
  query(params: ProductionContractQuery, page: PageQuery) {
    return client.get<PageResult<ProductionContractDto>>('productionContract.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<ProductionContractDto>(`productionContract.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<ProductionContractDto>>('productionContract.search', { keyword: keyword || '' });
  },

  save(dto: ProductionContractDto) {
    return client.post<ProductionContractDto>('productionContract.save', dto);
  },

  saveClause(contractId: number, command: { clauseId?: number; clauseContent?: string }) {
    return client.post<ProductionContractDto>(`productionContract.saveClause?contractId=${contractId}`, command);
  },

  delete(id: number) {
    return client.post(`productionContract.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<ProductionContractDto>(`productionContract.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<ProductionContractDto>(`productionContract.revoke?id=${id}`);
  },

  queryAvailableSchedules(contractId: number) {
    return client.get<ProductionScheduleDto[]>(`productionContract.queryAvailableSchedules?contractId=${contractId}`);
  },

  listSchedules(contractId: number) {
    return client.get<ProductionScheduleDto[]>(`productionContract.listSchedules?contractId=${contractId}`);
  },

  addItemsFromSchedules(contractId: number, scheduleIds: number[]) {
    return client.post<ProductionContractDto>(`productionContract.addItemsFromSchedules?contractId=${contractId}`, scheduleIds);
  },

  removeItem(contractId: number, itemId: number) {
    return client.post<ProductionContractDto>(`productionContract.removeItem?contractId=${contractId}&itemId=${itemId}`);
  },

  regenerateContract(contractId: number) {
    return client.post<ProductionContractDto>(`productionContract.regenerateContract?contractId=${contractId}`);
  },

  updateItems(contractId: number, items: { id?: number; scheduleQty?: number | null; unitPrice?: number | null; currency?: string | null; deliveryDate?: string | null }[]) {
    return client.post<ProductionContractDto>(
      `productionContract.updateItems?contractId=${contractId}`,
      items.map(item => ({
        id: item.id,
        scheduleQty: item.scheduleQty,
        unitPrice: item.unitPrice,
        currency: item.currency,
        deliveryDate: item.deliveryDate,
      })),
    );
  },

  listScheduleFees(scheduleId: number) {
    return client.get<ProductionContractFeeDto[]>(`productionContract.listScheduleFees?scheduleId=${scheduleId}`);
  },

  saveScheduleFee(scheduleId: number, fee: ProductionContractFeeDto) {
    return client.post<ProductionContractFeeDto>(`productionContract.saveScheduleFee?scheduleId=${scheduleId}`, fee);
  },

  deleteScheduleFee(scheduleId: number, feeId: number) {
    return client.post(`productionContract.deleteScheduleFee?scheduleId=${scheduleId}&feeId=${feeId}`);
  },
};

export default productionContractApi;
