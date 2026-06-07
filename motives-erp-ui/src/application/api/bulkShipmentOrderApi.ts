import client from '@/framework/util/apiClient.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto';
import type { BulkShipmentOrderQuery } from '@/application/model/query/BulkShipmentOrderQuery';
import type { ShipmentFeeDto } from '@/application/model/dto/ShipmentFeeDto';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const bulkShipmentOrderApi = {
  search(keyword: string) {
    return client.get<BulkShipmentOrderDto[]>(`bulkShipmentOrder.search?keyword=${encodeURIComponent(keyword)}`);
  },

  getById(id: number) {
    return client.get<BulkShipmentOrderDto>(`bulkShipmentOrder.getById?id=${id}`);
  },

  query(query: BulkShipmentOrderQuery, page: PageQuery) {
    return client.get<PageResult<BulkShipmentOrderDto>>('bulkShipmentOrder.query', { ...query, ...page });
  },

  save(dto: BulkShipmentOrderDto) {
    return client.post<BulkShipmentOrderDto>('bulkShipmentOrder.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`bulkShipmentOrder.delete?orderId=${id}`);
  },

  revoke(id: number) {
    return client.post<BulkShipmentOrderDto>(`bulkShipmentOrder.revoke?orderId=${id}`);
  },

  markBooked(id: number, loadingNo: string) {
    return client.post<BulkShipmentOrderDto>(`bulkShipmentOrder.markBooked?id=${id}&loadingNo=${encodeURIComponent(loadingNo)}`);
  },

  complete(id: number) {
    return client.post<BulkShipmentOrderDto>(`bulkShipmentOrder.complete?id=${id}`);
  },

  findFees(orderId: number) {
    return client.get<ShipmentFeeDto[]>(`bulkShipmentOrder.findFees?orderId=${orderId}`);
  },

  saveFees(orderId: number, fees: ShipmentFeeDto[]) {
    return client.post<ShipmentFeeDto[]>(`bulkShipmentOrder.saveFees?orderId=${orderId}`, fees);
  },

  createExportOrder(id: number, remark?: string) {
    const params = remark ? `?remark=${encodeURIComponent(remark)}` : '';
    return client.post<ExportOrderDto>(`shipment-orders/${id}/export-order${params}`);
  },

  listBulkShipments(bulkShipmentOrderId: number) {
    return client.get<BulkShipmentDto[]>(`bulkShipmentOrder.listBulkShipments?bulkShipmentOrderId=${bulkShipmentOrderId}`);
  },

  listAvailableBulkShipments(bulkShipmentOrderId: number) {
    return client.get<BulkShipmentDto[]>(`bulkShipmentOrder.listAvailableBulkShipments?bulkShipmentOrderId=${bulkShipmentOrderId}`);
  },

  addBulkShipments(bulkShipmentOrderId: number, bulkIds: number[]) {
    return client.post<BulkShipmentOrderDto>(`bulkShipmentOrder.addBulkShipments?bulkShipmentOrderId=${bulkShipmentOrderId}`, bulkIds);
  },

  removeBulkShipment(bulkShipmentOrderId: number, bulkId: number) {
    return client.post<BulkShipmentOrderDto>(`bulkShipmentOrder.removeBulkShipment?bulkShipmentOrderId=${bulkShipmentOrderId}&bulkId=${bulkId}`);
  },
};

export default bulkShipmentOrderApi;
