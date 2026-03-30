import client from '@/framework/util/apiClient.ts'
import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto.ts'
import type { BulkShipmentCostDto } from '@/application/model/dto/BulkShipmentCostDto.ts'
import type { BulkShipmentCostQuery } from '@/application/model/query/BulkShipmentCostQuery.ts'
import type { BulkShipmentCostSaveCommand } from '@/application/model/command/BulkShipmentCostSaveCommand.ts'
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts'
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

  effect(id: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.effect?id=${id}`)
  },

  revoke(id: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.revoke?id=${id}`)
  },

  recalculate(costId: number) {
    return client.post<BulkShipmentCostDto>(`bulkShipmentCost.recalculate?costId=${costId}`)
  },

  delete(id: number) {
    return client.delete<void>('bulkShipmentCost.delete', { id })
  },
}

export default bulkShipmentCostApi
