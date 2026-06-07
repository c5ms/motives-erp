import client from '@/framework/util/apiClient.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import type { ShipmentFeeDto } from '@/application/model/dto/ShipmentFeeDto';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const shipmentOrderApi = {
  search(keyword: string) {
    return client.get<ShipmentOrderDto[]>(`shipmentOrder.search?keyword=${encodeURIComponent(keyword)}`);
  },

  getById(id: number) {
    return client.get<ShipmentOrderDto>(`shipmentOrder.getById?id=${id}`);
  },

  query(query: ShipmentOrderQuery, page: PageQuery) {
    return client.get<PageResult<ShipmentOrderDto>>('shipmentOrder.query', { ...query, ...page });
  },

  save(dto: ShipmentOrderDto) {
    return client.post<ShipmentOrderDto>('shipmentOrder.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`shipmentOrder.delete?orderId=${id}`);
  },

  revoke(id: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.revoke?orderId=${id}`);
  },

  markBooked(id: number, loadingNo: string) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.markBooked?id=${id}&loadingNo=${encodeURIComponent(loadingNo)}`);
  },

  complete(id: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.complete?id=${id}`);
  },

  findFees(orderId: number) {
    return client.get<ShipmentFeeDto[]>(`shipmentOrder.findFees?orderId=${orderId}`);
  },

  saveFees(orderId: number, fees: ShipmentFeeDto[]) {
    return client.post<ShipmentFeeDto[]>(`shipmentOrder.saveFees?orderId=${orderId}`, fees);
  },

  createExportOrder(id: number, remark?: string) {
    const params = remark ? `?remark=${encodeURIComponent(remark)}` : '';
    return client.post<ExportOrderDto>(`shipment-orders/${id}/export-order${params}`);
  },

  listBulkShipments(shipmentOrderId: number) {
    return client.get<BulkShipmentDto[]>(`shipmentOrder.listBulkShipments?shipmentOrderId=${shipmentOrderId}`);
  },

  listAvailableBulkShipments(shipmentOrderId: number) {
    return client.get<BulkShipmentDto[]>(`shipmentOrder.listAvailableBulkShipments?shipmentOrderId=${shipmentOrderId}`);
  },

  addBulkShipments(shipmentOrderId: number, bulkIds: number[]) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.addBulkShipments?shipmentOrderId=${shipmentOrderId}`, bulkIds);
  },

  removeBulkShipment(shipmentOrderId: number, bulkId: number) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.removeBulkShipment?shipmentOrderId=${shipmentOrderId}&bulkId=${bulkId}`);
  },
};

export default shipmentOrderApi;
