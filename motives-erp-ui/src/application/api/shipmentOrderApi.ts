import client from '@/framework/util/apiClient.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const shipmentOrderApi = {
  getById(id: number) {
    return client.get<ShipmentOrderDto>(`shipmentOrder.getById?id=${id}`);
  },

  query(query: ShipmentOrderQuery, page: PageQuery) {
    return client.get<PageResult<ShipmentOrderDto>>('shipmentOrder.query', { ...query, ...page });
  },

  save(dto: ShipmentOrderDto) {
    return client.post<ShipmentOrderDto>('shipmentOrder.save', dto);
  },

  addBulks(orderId: number, bulkShipmentIds: number[]) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.addBulks?orderId=${orderId}`, bulkShipmentIds);
  },

  removeBulk(orderId: number, bulkShipmentId: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.removeBulk?orderId=${orderId}&bulkShipmentId=${bulkShipmentId}`);
  },

  listBulks(orderId: number) {
    return client.get<BulkCostDto[]>(`shipmentOrder.listBulks?orderId=${orderId}`);
  },

  listAvailableBulkShipments(orderId: number) {
    return client.get<BulkCostDto[]>(`shipmentOrder.listAvailableBulkShipments?orderId=${orderId}`);
  },

  listMaterials(orderId: number) {
    return client.get<MaterialShipmentDto[]>(`shipmentOrder.listMaterials?orderId=${orderId}`);
  },

  listAvailableReceiptItems(orderId: number) {
    return client.get<MaterialBatchDto[]>(`shipmentOrder.listAvailableReceiptItems?orderId=${orderId}`);
  },

  addMaterials(orderId: number, materialBatchIds: number[]) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.addMaterials?orderId=${orderId}`, materialBatchIds);
  },

  removeMaterial(orderId: number, materialShipmentId: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.removeMaterial?orderId=${orderId}&materialShipmentId=${materialShipmentId}`);
  },

  submit(orderId: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.submit?orderId=${orderId}`);
  },

  delete(orderId: number) {
    return client.post<void>(`shipmentOrder.delete?orderId=${orderId}`);
  },

  revoke(orderId: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.revoke?orderId=${orderId}`);
  },

  updateActualPackingNo(orderId: number, actualPackingNo?: string) {
    const value = actualPackingNo ?? '';
    return client.post<ShipmentOrderDto>(`shipmentOrder.updateActualPackingNo?orderId=${orderId}&actualPackingNo=${encodeURIComponent(value)}`);
  },

  recalculatePrices(orderId: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.recalculatePrices?orderId=${orderId}`);
  },
};

export default shipmentOrderApi;