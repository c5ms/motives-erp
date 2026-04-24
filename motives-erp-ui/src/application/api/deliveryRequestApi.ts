import client from '@/framework/util/apiClient.ts';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import type { DeliveryRequestQuery } from '@/application/model/query/DeliveryRequestQuery';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { MaterialPurchaseReceiptItemDto } from '@/application/model/dto/MaterialPurchaseReceiptItemDto';
import type { MaterialPurchaseShipmentDto } from '@/application/model/dto/MaterialPurchaseShipmentDto';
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
    return client.get<BulkShipmentDto[]>(`deliveryRequest.listBulks?requestId=${requestId}`);
  },

  listAvailableBulkShipments(requestId: number) {
    return client.get<BulkShipmentDto[]>(`deliveryRequest.listAvailableBulkShipments?requestId=${requestId}`);
  },

  listMaterials(requestId: number) {
    return client.get<MaterialPurchaseShipmentDto[]>(`deliveryRequest.listMaterials?requestId=${requestId}`);
  },

  listAvailableReceiptItems(requestId: number) {
    return client.get<MaterialPurchaseReceiptItemDto[]>(`deliveryRequest.listAvailableReceiptItems?requestId=${requestId}`);
  },

  addMaterials(requestId: number, receiptItemIds: number[]) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.addMaterials?requestId=${requestId}`, receiptItemIds);
  },

  removeMaterial(requestId: number, materialPurchaseShipmentId: number) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.removeMaterial?requestId=${requestId}&materialPurchaseShipmentId=${materialPurchaseShipmentId}`);
  },

  updateMaterialShipment(requestId: number, list: MaterialPurchaseShipmentDto[]) {
    return client.post<DeliveryRequestDto>(`deliveryRequest.updateMaterialShipment?requestId=${requestId}`, list);
  },

  updateBulkShipments(requestId: number, list: BulkShipmentDto[]) {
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
};

export default deliveryRequestApi;
