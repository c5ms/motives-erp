import client from '@/framework/util/apiClient.ts'
import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto.ts'
import type { BulkShipmentCostDetailDto } from '@/application/model/dto/BulkShipmentCostDetailDto.ts'
import type { BulkShipmentCostDto } from '@/application/model/dto/BulkShipmentCostDto.ts'
import type { BulkShipmentCostSummaryDto } from '@/application/model/dto/BulkShipmentCostSummaryDto.ts'
import type { BulkShipmentCostSummaryItemDto } from '@/application/model/dto/BulkShipmentCostSummaryItemDto.ts'
import type { BulkShipmentCostSummaryQueryResultDto } from '@/application/model/dto/BulkShipmentCostSummaryQueryResultDto.ts'
import type { BulkShipmentCostSummaryQuery } from '@/application/model/query/BulkShipmentCostSummaryQuery.ts'
import type { BulkShipmentCostQuery } from '@/application/model/query/BulkShipmentCostQuery.ts'
import type { BulkShipmentCostSaveCommand } from '@/application/model/command/BulkShipmentCostSaveCommand.ts'
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts'
import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto.ts'
import type { OtherFeeSimpleDto } from '@/application/model/dto/OtherFeeSimpleDto.ts'
import type { PageQuery, PageResult } from '@/framework/util/Query.ts'

const bulkShipmentCostApi = {
  query(params: BulkShipmentCostQuery, page: PageQuery) {
    return client.get<PageResult<BulkShipmentCostDto>>('bulkShipmentCost.query', { ...params, ...page })
  },

  getById(id: number) {
    return client.get<BulkShipmentCostDto>('bulkShipmentCost.getById', { id })
  },

  create(customerId: number, styleId: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.create?customerId=${customerId}&styleId=${styleId}`)
  },

  listAvailableShipments(customerId: number, styleId: number) {
    return client.get<BulkShipmentDto[]>('bulkShipmentCost.listAvailableShipments', { customerId, styleId })
  },

  listBoundShipments(costId: number) {
    return client.get<BulkShipmentDto[]>('bulkShipmentCost.listBoundShipments', { costId })
  },

  listMaterialCosts(costId: number) {
    return client.get<BulkMaterialCostDto[]>('bulkShipmentCost.listMaterialCosts', { costId })
  },

  listShippingCostDetails(costId: number) {
    return client.get<BulkShipmentCostDetailDto[]>('bulkShipmentCost.listShippingCostDetails', { costId })
  },

  addShipments(costId: number, shipmentIds: number[]) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.addShipments?costId=${costId}`, shipmentIds)
  },

  removeShipment(costId: number, shipmentId: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.removeShipment?costId=${costId}&shipmentId=${shipmentId}`)
  },

  save(command: BulkShipmentCostSaveCommand) {
    return client.post<BulkShipmentCostDto>('bulkShipmentCost.save', command)
  },

  submit(id: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.submit?id=${id}`)
  },

  revoke(id: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.revoke?id=${id}`)
  },

  recalculate(costId: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.recalculate?costId=${costId}`)
  },

  updateExchangeRates(costId: number, rates: CurrencyExchangeRateDto[]) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.updateExchangeRates?costId=${costId}`, rates)
  },

  updateCustomsTaxRates(costId: number, commands: { shipmentId: number; customsTaxRate: number }[]) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.updateCustomsTaxRates?costId=${costId}`, commands)
  },

  delete(id: number) {
    return client.delete<void>('bulkShipmentCost.delete', { id })
  },

  listAvailableOtherFees(costId: number) {
    return client.get<OtherFeeSimpleDto[]>('bulkShipmentCost.listAvailableOtherFees', { costId })
  },

  linkOtherFee(costId: number, otherFeeId: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.linkOtherFee?costId=${costId}&otherFeeId=${otherFeeId}`)
  },

  unlinkOtherFee(costId: number, otherFeeId: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.unlinkOtherFee?costId=${costId}&otherFeeId=${otherFeeId}`)
  },

  getSummary(costId: number) {
    return client.get<BulkShipmentCostSummaryDto>('bulkShipmentCost.getSummary', { costId })
  },

  querySummary(params: BulkShipmentCostSummaryQuery, page: PageQuery) {
    return client.get<BulkShipmentCostSummaryQueryResultDto>('bulkShipmentCostSummary.query', { ...params, ...page })
  },
}

export default bulkShipmentCostApi
