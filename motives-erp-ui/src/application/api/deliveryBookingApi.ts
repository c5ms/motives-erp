import client from '@/framework/util/apiClient.ts';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto';
import type { DeliveryBookingQuery } from '@/application/model/query/DeliveryBookingQuery';
import type { DeliveryBookingCreateCommand } from '@/application/model/command/DeliveryBookingCreateCommand';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto.ts';
import type { DeliveryBookingFeeDto } from '@/application/model/dto/DeliveryBookingFeeDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export interface DeliveryBookingFeeAllocationDto {
  id: number;
  deliveryBookingId?: number;
  deliveryBookingFeeId?: number;
  feeType?: string;
  bulkShipmentId?: number;
  materialShipmentId?: number;
  invoiceNo?: string;
  currency?: string;
  allocatedAmount?: number;
  forwarderName?: string;
}

export interface MarkupCoefficientChangeCheckResult {
  needConfirm?: boolean;
  message?: string;
  oldCoefficient?: number;
  newCoefficient?: number;
  affectedCount?: number;
}

const deliveryBookingApi = {
  query(params: DeliveryBookingQuery, page: PageQuery) {
    return client.get<PageResult<DeliveryBookingDto>>('deliveryBooking.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<DeliveryBookingDto>(`deliveryBooking.getById?id=${id}`);
  },

  create(command: DeliveryBookingCreateCommand) {
    return client.post<DeliveryBookingDto>('deliveryBooking.create', command);
  },

  save(dto: DeliveryBookingDto) {
    return client.post<DeliveryBookingDto>('deliveryBooking.save', dto);
  },

  delete(id: number) {
    return client.post(`deliveryBooking.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.revoke?id=${id}`);
  },

  addDeliveryRequests(bookingId: number, deliveryRequestIds: number[]) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.addDeliveryRequests?bookingId=${bookingId}`, deliveryRequestIds);
  },

  removeDeliveryRequests(bookingId: number, requestIds: number[]) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.removeDeliveryRequests?bookingId=${bookingId}`, requestIds);
  },

  listBoundDeliveryRequests(bookingId: number) {
    return client.get<DeliveryRequestDto[]>(`deliveryBooking.listBoundDeliveryRequests?bookingId=${bookingId}`);
  },

  listAvailableDeliveryRequests(bookingId: number) {
    return client.get<DeliveryRequestDto[]>(`deliveryBooking.listAvailableDeliveryRequests?bookingId=${bookingId}`);
  },

  listBulkShipments(bookingId: number) {
    return client.get<BulkCostDto[]>(`deliveryBooking.listBulkShipments?bookingId=${bookingId}`);
  },

  listMaterialShipments(bookingId: number) {
    return client.get<MaterialShipmentDto[]>(`deliveryBooking.listMaterialShipments?bookingId=${bookingId}`);
  },

  updateFees(bookingId: number, fees: DeliveryBookingFeeDto[]) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.updateFees?bookingId=${bookingId}`, fees);
  },

  markMaterialShipmentStocked(materialShipmentId: number, isStocked: boolean) {
    return client.post(`deliveryBooking.markMaterialShipmentStocked?materialShipmentId=${materialShipmentId}&isStocked=${isStocked}`);
  },

  allocateShippingCost(bookingId: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.allocateShippingCost?bookingId=${bookingId}`);
  },

  recalculateCosts(bookingId: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.recalculateCosts?bookingId=${bookingId}`);
  },

  listFeeAllocations(bookingId: number) {
    return client.get<DeliveryBookingFeeAllocationDto[]>(`deliveryBooking.listFeeAllocations?bookingId=${bookingId}`);
  },

  listShipmentFeeAllocations(shipmentId: number) {
    return client.get<DeliveryBookingFeeAllocationDto[]>(`deliveryBooking.listShipmentFeeAllocations?shipmentId=${shipmentId}`);
  },

  listShipmentFeeAllocationsByBooking(bookingId: number) {
    return client.get<Record<number, DeliveryBookingFeeAllocationDto[]>>(`deliveryBooking.listShipmentFeeAllocationsByBooking?bookingId=${bookingId}`);
  },

  listMaterialShipmentFeeAllocations(materialShipmentId: number) {
    return client.get<DeliveryBookingFeeAllocationDto[]>(`deliveryBooking.listMaterialShipmentFeeAllocations?materialShipmentId=${materialShipmentId}`);
  },

  listMaterialShipmentFeeAllocationsByBooking(bookingId: number) {
    return client.get<Record<number, DeliveryBookingFeeAllocationDto[]>>(`deliveryBooking.listMaterialShipmentFeeAllocationsByBooking?bookingId=${bookingId}`);
  },
};

export default deliveryBookingApi;