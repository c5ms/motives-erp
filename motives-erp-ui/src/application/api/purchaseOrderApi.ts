import client from '@/framework/util/apiClient.ts';
import type { PurchaseOrderQuery } from '@/application/model/query/PurchaseOrderQuery.ts';
import type { AvailableScheduleQuery } from '@/application/model/query/AvailableScheduleQuery.ts';
import type { AvailableMaterialRequestQuery } from '@/application/model/query/AvailableMaterialRequestQuery.ts';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto.ts';
import type { AvailableScheduleDto } from '@/application/model/dto/AvailableScheduleDto.ts';
import type { PurchaseScheduleDto } from '@/application/model/dto/PurchaseScheduleDto';
import type { PurchaseOrderEntryDto } from '@/application/model/dto/PurchaseOrderEntryDto.ts';
import type { PurchaseOrderFeeDto } from '@/application/model/dto/PurchaseOrderFeeDto';
import type { PurchaseScheduleQuery } from '@/application/model/query/PurchaseScheduleQuery.ts';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto.ts';
import type { CreateScheduleFromRequestCommandDto } from '@/application/model/command/CreateScheduleFromRequestCommandDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const purchaseOrderApi = {
  query(params: PurchaseOrderQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseOrderDto>>('PurchaseOrder.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<PurchaseOrderDto>(`PurchaseOrder.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<PurchaseOrderDto>>('PurchaseOrder.search', { keyword: keyword || '' });
  },

  save(dto: PurchaseOrderDto) {
    return client.post<PurchaseOrderDto>('PurchaseOrder.save', dto);
  },

  setClause(contractId: number, command: { clauseId?: number; clauseContent?: string }) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.setClause?contractId=${contractId}`, command);
  },

  delete(id: number) {
    return client.post(`PurchaseOrder.delete?id=${id}`);
  },

  review(id: number) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.review?id=${id}`);
  },

  submit(id: number) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.revoke?id=${id}`);
  },

  listSchedules(contractId: number) {
    return client.get<PurchaseScheduleDto[]>(`PurchaseOrder.listSchedules?contractId=${contractId}`);
  },

  listEntries(contractId: number) {
    return client.get<PurchaseOrderEntryDto[]>(`PurchaseOrder.listEntries?contractId=${contractId}`);
  },

  queryAvailableSchedules(contractId: number) {
    return client.get<PurchaseScheduleDto[]>(`PurchaseOrder.queryAvailableSchedules?contractId=${contractId}`);
  },

  queryAvailableSchedulesPage(contractId: number, params: PurchaseScheduleQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseScheduleDto>>('PurchaseOrder.queryAvailableSchedulesPage', { contractId, ...params, ...page });
  },

  addItemsFromSchedules(contractId: number, scheduleIds: number[]) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.addItemsFromSchedules?contractId=${contractId}`, scheduleIds);
  },

  removeItem(contractId: number, purchaseId: number) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.removeItem?contractId=${contractId}&purchaseId=${purchaseId}`);
  },

  regenerateContract(contractId: number) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.regenerateContract?contractId=${contractId}`);
  },

  markEntryCompleted(entryId: number, completed: boolean) {
    return client.post<PurchaseOrderEntryDto>(`PurchaseOrder.markEntryCompleted?entryId=${entryId}&completed=${completed}`);
  },

  listFees(contractId: number) {
    return client.get<PurchaseOrderFeeDto[]>('PurchaseOrder.listContractFees', { contractId });
  },

  saveFee(contractId: number, dto: PurchaseOrderFeeDto) {
    return client.post<PurchaseOrderFeeDto>(`PurchaseOrder.saveContractFee?contractId=${contractId}`, dto);
  },

  deleteFee(contractId: number, feeId: number) {
    return client.post(`PurchaseOrder.deleteContractFee?contractId=${contractId}&feeId=${feeId}`);
  },

  queryAvailableSchedulesForShipment(params: AvailableScheduleQuery, page: PageQuery) {
    return client.get<PageResult<AvailableScheduleDto>>('PurchaseOrder.queryAvailableSchedulesForShipment', { ...params, ...page });
  },

  queryAvailableMaterialRequests(contractId: number, query: AvailableMaterialRequestQuery) {
    return client.get<MaterialRequestDto[]>('PurchaseOrder.queryAvailableMaterialRequests', { contractId, ...query });
  },

  createSchedulesFromRequests(contractId: number, commands: CreateScheduleFromRequestCommandDto[]) {
    return client.post<PurchaseOrderDto>(`PurchaseOrder.createSchedulesFromRequests?contractId=${contractId}`, commands);
  },
};

export default purchaseOrderApi;
