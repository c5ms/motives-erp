import client from '@/framework/util/apiClient.ts';
import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto.ts';
import type { BulkShipmentCostDetailDto } from '@/application/model/dto/BulkShipmentCostDetailDto.ts';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { BulkCostQuery } from '@/application/model/query/BulkCostQuery.ts';
import type { BulkCostSaveCommand } from '@/application/model/command/BulkCostSaveCommand.ts';
import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto.ts';
import type { OtherFeeSimpleDto } from '@/application/model/dto/OtherFeeSimpleDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const bulkCostApi = {
  query(params: BulkCostQuery, page: PageQuery) {
    return client.get<PageResult<BulkCostDto>>('bulkCost.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<BulkCostDto>('bulkCost.getById', { id });
  },

  create(customerId: number, styleId: number) {
    return client.post<BulkCostDto>(`bulkCost.create?customerId=${customerId}&styleId=${styleId}`);
  },

  listAvailableShipments(customerId: number, styleId: number) {
    return client.get<BulkShipmentDto[]>('bulkCost.listAvailableShipments', { customerId, styleId });
  },

  listBoundShipments(costId: number) {
    return client.get<BulkShipmentDto[]>('bulkCost.listBoundShipments', { costId });
  },

  listMaterialCosts(costId: number) {
    return client.get<BulkMaterialCostDto[]>('bulkCost.listMaterialCosts', { costId });
  },

  listShippingCostDetails(costId: number) {
    return client.get<BulkShipmentCostDetailDto[]>('bulkCost.listShippingCostDetails', { costId });
  },

  addShipments(costId: number, shipmentIds: number[]) {
    return client.post<BulkCostDto>(`bulkCost.addShipments?costId=${costId}`, shipmentIds);
  },

  removeShipment(costId: number, shipmentId: number) {
    return client.post<BulkCostDto>(`bulkCost.removeShipment?costId=${costId}&shipmentId=${shipmentId}`);
  },

  save(command: BulkCostSaveCommand) {
    return client.post<BulkCostDto>('bulkCost.save', command);
  },

  submit(id: number) {
    return client.post<BulkCostDto>(`bulkCost.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<BulkCostDto>(`bulkCost.revoke?id=${id}`);
  },

  recalculate(costId: number) {
    return client.post<BulkCostDto>(`bulkCost.recalculate?costId=${costId}`);
  },

  updateExchangeRates(costId: number, rates: CurrencyExchangeRateDto[]) {
    return client.post<BulkCostDto>(`bulkCost.updateExchangeRates?costId=${costId}`, rates);
  },

  updateCustomsTaxRates(costId: number, commands: { shipmentId: number; customsTaxRate: number }[]) {
    return client.post<BulkCostDto>(`bulkCost.updateCustomsTaxRates?costId=${costId}`, commands);
  },

  delete(id: number) {
    return client.delete<void>('bulkCost.delete', { id });
  },

  listAvailableOtherFees(costId: number) {
    return client.get<OtherFeeSimpleDto[]>('bulkCost.listAvailableOtherFees', { costId })
  },

  linkOtherFee(costId: number, otherFeeId: number) {
    return client.post<BulkCostDto>(`bulkCost.linkOtherFee?costId=${costId}&otherFeeId=${otherFeeId}`)
  },

  unlinkOtherFee(costId: number, otherFeeId: number) {
    return client.post<BulkCostDto>(`bulkCost.unlinkOtherFee?costId=${costId}&otherFeeId=${otherFeeId}`)
  },
};

export default bulkCostApi;
