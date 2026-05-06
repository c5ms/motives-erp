import client from '@/framework/util/apiClient.ts';
import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto.ts';
import type { BulkShipmentCostDetailDto } from '@/application/model/dto/BulkShipmentCostDetailDto.ts';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { BulkCostQuery } from '@/application/model/query/BulkCostQuery.ts';
import type { BulkCostSaveCommand } from '@/application/model/command/BulkCostSaveCommand.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto.ts';
import type { OtherFeeSimpleDto } from '@/application/model/dto/OtherFeeSimpleDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const bulkShipmentCostApi = {
  query(params: BulkCostQuery, page: PageQuery) {
    return client.get<PageResult<BulkCostDto>>('bulkShipmentCost.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<BulkCostDto>('bulkShipmentCost.getById', { id });
  },

  create(customerId: number, styleId: number) {
    return client.post<BulkCostDto>(`bulkShipmentCost.create?customerId=${customerId}&styleId=${styleId}`);
  },

  listAvailableShipments(customerId: number, styleId: number) {
    return client.get<BulkShipmentDto[]>('bulkShipmentCost.listAvailableShipments', { customerId, styleId });
  },

  listBoundShipments(costId: number) {
    return client.get<BulkShipmentDto[]>('bulkShipmentCost.listBoundShipments', { costId });
  },

  listMaterialCosts(costId: number) {
    return client.get<BulkMaterialCostDto[]>('bulkShipmentCost.listMaterialCosts', { costId });
  },

  listShippingCostDetails(costId: number) {
    return client.get<BulkShipmentCostDetailDto[]>('bulkShipmentCost.listShippingCostDetails', { costId });
  },

  addShipments(costId: number, shipmentIds: number[]) {
    return client.post<BulkCostDto>(`bulkShipmentCost.addShipments?costId=${costId}`, shipmentIds);
  },

  removeShipment(costId: number, shipmentId: number) {
    return client.post<BulkCostDto>(`bulkShipmentCost.removeShipment?costId=${costId}&shipmentId=${shipmentId}`);
  },

  save(command: BulkCostSaveCommand) {
    return client.post<BulkCostDto>('bulkShipmentCost.save', command);
  },

  submit(id: number) {
    return client.post<BulkCostDto>(`bulkShipmentCost.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<BulkCostDto>(`bulkShipmentCost.revoke?id=${id}`);
  },

  recalculate(costId: number) {
    return client.post<BulkCostDto>(`bulkShipmentCost.recalculate?costId=${costId}`);
  },

  updateExchangeRates(costId: number, rates: CurrencyExchangeRateDto[]) {
    return client.post<BulkCostDto>(`bulkShipmentCost.updateExchangeRates?costId=${costId}`, rates);
  },

  updateCustomsTaxRates(costId: number, commands: { shipmentId: number; customsTaxRate: number }[]) {
    return client.post<BulkCostDto>(`bulkShipmentCost.updateCustomsTaxRates?costId=${costId}`, commands);
  },

  delete(id: number) {
    return client.delete<void>('bulkShipmentCost.delete', { id });
  },

  listAvailableOtherFees(costId: number) {
    return client.get<OtherFeeSimpleDto[]>('bulkShipmentCost.listAvailableOtherFees', { costId })
  },

  linkOtherFee(costId: number, otherFeeId: number) {
    return client.post<BulkCostDto>(`bulkShipmentCost.linkOtherFee?costId=${costId}&otherFeeId=${otherFeeId}`)
  },

  unlinkOtherFee(costId: number, otherFeeId: number) {
    return client.post<BulkCostDto>(`bulkShipmentCost.unlinkOtherFee?costId=${costId}&otherFeeId=${otherFeeId}`)
  },
};

export default bulkShipmentCostApi;
