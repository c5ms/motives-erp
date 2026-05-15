import client from '@/framework/util/apiClient.ts';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import type { DeliveryRequestQuery } from '@/application/model/query/DeliveryRequestQuery';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const deliveryRequestApi = {
  getById(id: number) {
    return client.get<DeliveryRequestDto>(`deliveryRequest.getById?id=${id}`);
  },

  query(query: DeliveryRequestQuery, page: PageQuery) {
    return client.get<PageResult<DeliveryRequestDto>>('deliveryRequest.query', { ...query, ...page });
  },

  save(dto: DeliveryRequestDto) {
    return client.post<DeliveryRequestDto>('deliveryRequest.save', dto);
  },

  addBulks(requestId: number, bulkShipmentIds: number[]) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.addBulks?requestId=${requestId}`, bulkShipmentIds);
  },

  removeBulk(requestId: number, bulkShipmentId: number) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.removeBulk?requestId=${requestId}&bulkShipmentId=${bulkShipmentId}`);
  },

  listBulks(requestId: number) {
    return client.get<BulkCostDto[]>(`deliveryRequest.listBulks?requestId=${requestId}`);
  },

  listAvailableBulkShipments(requestId: number) {
    return client.get<BulkCostDto[]>(`deliveryRequest.listAvailableBulkShipments?requestId=${requestId}`);
  },

  listMaterials(requestId: number) {
    return client.get<MaterialShipmentDto[]>(`deliveryRequest.listMaterials?requestId=${requestId}`);
  },

  listAvailableReceiptItems(requestId: number) {
    return client.get<MaterialBatchDto[]>(`deliveryRequest.listAvailableReceiptItems?requestId=${requestId}`);
  },

  addMaterials(requestId: number, materialBatchIds: number[]) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.addMaterials?requestId=${requestId}`, materialBatchIds);
  },

  removeMaterial(requestId: number, materialShipmentId: number) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.removeMaterial?requestId=${requestId}&materialShipmentId=${materialShipmentId}`);
  },

  updateMaterialShipment(requestId: number, list: MaterialShipmentDto[]) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.updateMaterialShipment?requestId=${requestId}`, list);
  },

  updateBulkShipments(requestId: number, list: BulkCostDto[]) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.updateBulkShipments?requestId=${requestId}`, list);
  },

  submit(requestId: number) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.submit?requestId=${requestId}`);
  },

  delete(requestId: number) {
    return client.post<void>(`deliveryRequest.delete?requestId=${requestId}`);
  },

  revoke(requestId: number) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.revoke?requestId=${requestId}`);
  },

  updateActualPackingNo(requestId: number, actualPackingNo?: string) {
    const value = actualPackingNo ?? '';
    return client.post<DeliveryRequestDto>(`deliveryRequest.updateActualPackingNo?requestId=${requestId}&actualPackingNo=${encodeURIComponent(value)}`);
  },

  recalculatePrices(requestId: number) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.recalculatePrices?requestId=${requestId}`);
  },
};

export default deliveryRequestApi;
