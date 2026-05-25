import client from '@/framework/util/apiClient.ts';
import type { LogisticsAcceptanceDto } from '@/application/model/dto/LogisticsAcceptanceDto';
import type { LogisticsAcceptanceQuery } from '@/application/model/query/LogisticsAcceptanceQuery';
import type { LogisticsAcceptanceCreateCommand } from '@/application/model/command/LogisticsAcceptanceCreateCommand';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto.ts';
import type { LogisticsFeeDto } from '@/application/model/dto/LogisticsFeeDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export interface LogisticsFeeAllocationDto {
  id: number;
  logisticsAcceptanceId?: number;
  logisticsFeeId?: number;
  feeType?: string;
  bulkShipmentId?: number;
  materialShipmentId?: number;
  invoiceNo?: string;
  currency?: string;
  allocatedAmount?: number;
  forwarderName?: string;
}

export interface MarkupCoefficientChangeCheckResult {
  needConfirm?: boolean;
  message?: string;
  oldCoefficient?: number;
  newCoefficient?: number;
  affectedCount?: number;
}

const logisticsAcceptanceApi = {
  query(params: LogisticsAcceptanceQuery, page: PageQuery) {
    return client.get<PageResult<LogisticsAcceptanceDto>>('logisticsAcceptance.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<LogisticsAcceptanceDto>(`logisticsAcceptance.getById?id=${id}`);
  },

  create(command: LogisticsAcceptanceCreateCommand) {
    return client.post<LogisticsAcceptanceDto>('logisticsAcceptance.create', command);
  },

  save(dto: LogisticsAcceptanceDto) {
    return client.post<LogisticsAcceptanceDto>('logisticsAcceptance.save', dto);
  },

  delete(id: number) {
    return client.post(`logisticsAcceptance.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<LogisticsAcceptanceDto>(`logisticsAcceptance.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<LogisticsAcceptanceDto>(`logisticsAcceptance.revoke?id=${id}`);
  },

  addShipmentOrders(acceptanceId: number, shipmentOrderIds: number[]) {
    return client.post<LogisticsAcceptanceDto>(`logisticsAcceptance.addShipmentOrders?acceptanceId=${acceptanceId}`, shipmentOrderIds);
  },

  removeShipmentOrders(acceptanceId: number, orderIds: number[]) {
    return client.post<LogisticsAcceptanceDto>(`logisticsAcceptance.removeShipmentOrders?acceptanceId=${acceptanceId}`, orderIds);
  },

  listBoundShipmentOrders(acceptanceId: number) {
    return client.get<ShipmentOrderDto[]>(`logisticsAcceptance.listBoundShipmentOrders?acceptanceId=${acceptanceId}`);
  },

  listAvailableShipmentOrders(acceptanceId: number) {
    return client.get<ShipmentOrderDto[]>(`logisticsAcceptance.listAvailableShipmentOrders?acceptanceId=${acceptanceId}`);
  },

  listBulkShipments(acceptanceId: number) {
    return client.get<BulkCostDto[]>(`logisticsAcceptance.listBulkShipments?acceptanceId=${acceptanceId}`);
  },

  listMaterialShipments(acceptanceId: number) {
    return client.get<MaterialShipmentDto[]>(`logisticsAcceptance.listMaterialShipments?acceptanceId=${acceptanceId}`);
  },

  updateFees(acceptanceId: number, fees: LogisticsFeeDto[]) {
    return client.post<LogisticsAcceptanceDto>(`logisticsAcceptance.updateFees?acceptanceId=${acceptanceId}`, fees);
  },

  markMaterialShipmentStocked(materialShipmentId: number, isStocked: boolean) {
    return client.post(`logisticsAcceptance.markMaterialShipmentStocked?materialShipmentId=${materialShipmentId}&isStocked=${isStocked}`);
  },

  allocateShippingCost(acceptanceId: number) {
    return client.post<LogisticsAcceptanceDto>(`logisticsAcceptance.allocateShippingCost?acceptanceId=${acceptanceId}`);
  },

  recalculateCosts(acceptanceId: number) {
    return client.post<LogisticsAcceptanceDto>(`logisticsAcceptance.recalculateCosts?acceptanceId=${acceptanceId}`);
  },

  listFeeAllocations(acceptanceId: number) {
    return client.get<LogisticsFeeAllocationDto[]>(`logisticsAcceptance.listFeeAllocations?acceptanceId=${acceptanceId}`);
  },

  listShipmentFeeAllocations(shipmentId: number) {
    return client.get<LogisticsFeeAllocationDto[]>(`logisticsAcceptance.listShipmentFeeAllocations?shipmentId=${shipmentId}`);
  },

  listShipmentFeeAllocationsByAcceptance(acceptanceId: number) {
    return client.get<Record<number, LogisticsFeeAllocationDto[]>>(`logisticsAcceptance.listShipmentFeeAllocationsByAcceptance?acceptanceId=${acceptanceId}`);
  },

  listMaterialShipmentFeeAllocations(materialShipmentId: number) {
    return client.get<LogisticsFeeAllocationDto[]>(`logisticsAcceptance.listMaterialShipmentFeeAllocations?materialShipmentId=${materialShipmentId}`);
  },

  listMaterialShipmentFeeAllocationsByAcceptance(acceptanceId: number) {
    return client.get<Record<number, LogisticsFeeAllocationDto[]>>(`logisticsAcceptance.listMaterialShipmentFeeAllocationsByAcceptance?acceptanceId=${acceptanceId}`);
  },
};

export default logisticsAcceptanceApi;
