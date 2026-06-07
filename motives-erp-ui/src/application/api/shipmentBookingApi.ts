import client from '@/framework/util/apiClient.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ShipmentBookingQuery } from '@/application/model/query/ShipmentBookingQuery';
import type { ShipmentFeeDto } from '@/application/model/dto/ShipmentFeeDto';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { MaterialPackingDto } from '@/application/model/dto/MaterialPackingDto';
import type { LogisticsFeeAllocationDto } from '@/application/model/dto/LogisticsFeeAllocationDto';
import type { ArrangeWarehouseCommand } from '@/application/model/command/ArrangeWarehouseCommand';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const shipmentBookingApi = {
  search(keyword: string) {
    return client.get<ShipmentBookingDto[]>(`shipmentBooking.search?keyword=${encodeURIComponent(keyword)}`);
  },

  getById(id: number) {
    return client.get<ShipmentBookingDto>(`shipmentBooking.getById?id=${id}`);
  },

  query(query: ShipmentBookingQuery, page: PageQuery) {
    return client.get<PageResult<ShipmentBookingDto>>('shipmentBooking.query', { ...query, ...page });
  },

  save(dto: ShipmentBookingDto) {
    return client.post<ShipmentBookingDto>('shipmentBooking.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`shipmentBooking.delete?bookingId=${id}`);
  },

  cancel(bookingId: number) {
    return client.post<void>(`shipmentBooking.cancel?bookingId=${bookingId}`);
  },

  activate(bookingId: number) {
    return client.post<void>(`shipmentBooking.activate?bookingId=${bookingId}`);
  },

  confirmWarehoused(id: number) {
    return client.post<ShipmentBookingDto>(`shipmentBooking.confirmWarehoused?id=${id}`);
  },

  complete(id: number) {
    return client.post<ShipmentBookingDto>(`shipmentBooking.complete?id=${id}`);
  },

  revoke(id: number) {
    return client.post<ShipmentBookingDto>(`shipmentBooking.revoke?id=${id}`);
  },

  listAvailableShipmentOrders(bookingId: number) {
    return client.get<BulkShipmentOrderDto[]>(`shipmentBooking.listAvailableShipmentOrders?bookingId=${bookingId}`);
  },

  listShipmentOrders(bookingId: number) {
    return client.get<BulkShipmentOrderDto[]>(`shipmentBooking.listShipmentOrders?bookingId=${bookingId}`);
  },

  listBulkShipments(bookingId: number) {
    return client.get<BulkShipmentDto[]>(`shipmentBooking.listBulkShipments?bookingId=${bookingId}`);
  },

  linkShipmentOrders(bookingId: number, shipmentOrderIds: number[]) {
    return client.post<void>(`shipmentBooking.linkShipmentOrders?bookingId=${bookingId}`, shipmentOrderIds);
  },

  unlinkShipmentOrders(bookingId: number, shipmentOrderIds: number[]) {
    return client.post<void>(`shipmentBooking.unlinkShipmentOrders?bookingId=${bookingId}`, shipmentOrderIds);
  },

  findFees(bookingId: number) {
    return client.get<ShipmentFeeDto[]>(`shipmentBooking.findFees?bookingId=${bookingId}`);
  },

  saveFees(bookingId: number, fees: ShipmentFeeDto[]) {
    return client.post<ShipmentFeeDto[]>(`shipmentBooking.saveFees?bookingId=${bookingId}`, fees);
  },

  addFee(bookingId: number, fee: ShipmentFeeDto) {
    return client.post<ShipmentFeeDto>(`shipmentBooking.addFee?bookingId=${bookingId}`, fee);
  },

  removeFee(bookingId: number, feeId: number) {
    return client.post<void>(`shipmentBooking.removeFee?bookingId=${bookingId}&feeId=${feeId}`);
  },

  updateFee(bookingId: number, feeId: number, fee: ShipmentFeeDto) {
    return client.post<ShipmentFeeDto>(`shipmentBooking.updateFee?bookingId=${bookingId}&feeId=${feeId}`, fee);
  },

  listMaterialPackings(bookingId: number) {
    return client.get<MaterialPackingDto[]>(`shipmentBooking.listMaterialPackings?bookingId=${bookingId}`);
  },

  updateMaterialPacking(dto: MaterialPackingDto) {
    return client.post<MaterialPackingDto>('shipmentBooking.updateMaterialPacking', dto);
  },

  batchUpdateMaterialPackings(bookingId: number, dtos: MaterialPackingDto[]) {
    return client.post<MaterialPackingDto[]>(`shipmentBooking.batchUpdateMaterialPackings?bookingId=${bookingId}`, dtos);
  },

  createFromShipmentOrder(command: {
    bulkShipmentOrderId: number;
    bookingInstruction: string;
    containerType?: string;
    containerQuantity?: number;
    containerMode?: string;
    portOfLoading?: string;
    portOfDestination?: string;
    consignee?: string;
    consigneeEn?: string;
    consigneeAddress?: string;
    notifier?: string;
  }) {
    return client.post<ShipmentBookingDto>('shipmentBooking.createFromShipmentOrder', command);
  },

  arrangeWarehouse(bookingId: number, command: ArrangeWarehouseCommand) {
    return client.post<ShipmentBookingDto>(`shipmentBooking.arrangeWarehouse?bookingId=${bookingId}`, command);
  },

  allocateFees(bookingId: number) {
    return client.post<void>(`shipmentBooking.allocateFees?id=${bookingId}`);
  },

  listFeeAllocations(bookingId: number) {
    return client.get<LogisticsFeeAllocationDto[]>(`shipmentBooking.listFeeAllocations?id=${bookingId}`);
  },
};

export default shipmentBookingApi;