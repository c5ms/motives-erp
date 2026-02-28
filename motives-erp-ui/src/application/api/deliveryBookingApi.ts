import http from "@/application/common/http.ts";
import type { PageQuery, PageResult } from "@/framework/util/useApiClient.ts";
import type { DeliveryBookingDto } from "@/application/model/dto/DeliveryBookingDto"
import type { DeliveryBookingQuery } from "@/application/model/query/DeliveryBookingQuery"
import type { DeliveryBookingCreateCommand } from "@/application/model/command/DeliveryBookingCreateCommand"
import type { DeliveryRequestDto } from "@/application/model/dto/DeliveryRequestDto"
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto"
import type { DeliveryBookingFeeDto } from "@/application/model/dto/DeliveryBookingFeeDto"
import type { DeliveryBookingMarkBookedCommand } from "@/application/model/command/DeliveryBookingMarkBookedCommand"
import type { DeliveryBookingMarkCargoReadyCommand } from "@/application/model/command/DeliveryBookingMarkCargoReadyCommand"
import type { DeliveryBookingMarkShippedCommand } from "@/application/model/command/DeliveryBookingMarkShippedCommand"
import type { DeliveryBookingMarkDeliveredCommand } from "@/application/model/command/DeliveryBookingMarkDeliveredCommand"

const deliveryBookingApi = {
  query(params: DeliveryBookingQuery, page: PageQuery) {
    return http.get<PageResult<DeliveryBookingDto>>("deliveryBooking.query", { ...params, ...page });
  },

  getById(id: number) {
    return http.get<DeliveryBookingDto>(`deliveryBooking.getById?id=${id}`);
  },

  create(command: DeliveryBookingCreateCommand) {
    return http.post<DeliveryBookingDto>("deliveryBooking.create", command);
  },

  save(dto: DeliveryBookingDto) {
    return http.post<DeliveryBookingDto>("deliveryBooking.save", dto);
  },

  delete(id: number) {
    return http.post(`deliveryBooking.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.revoke?id=${id}`);
  },

  addDeliveryRequests(bookingId: number, deliveryRequestIds: number[]) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.addDeliveryRequests?bookingId=${bookingId}`, deliveryRequestIds);
  },

  removeDeliveryRequests(bookingId: number, requestIds: number[]) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.removeDeliveryRequests?bookingId=${bookingId}`, requestIds);
  },

  listBoundDeliveryRequests(bookingId: number) {
    return http.get<DeliveryRequestDto[]>(`deliveryBooking.listBoundDeliveryRequests?bookingId=${bookingId}`);
  },

  listAvailableDeliveryRequests(bookingId: number) {
    return http.get<DeliveryRequestDto[]>(`deliveryBooking.listAvailableDeliveryRequests?bookingId=${bookingId}`);
  },

  listBulkShipments(bookingId: number) {
    return http.get<BulkShipmentDto[]>(`deliveryBooking.listBulkShipments?bookingId=${bookingId}`);
  },

  updateFees(bookingId: number, fees: DeliveryBookingFeeDto[]) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.updateFees?bookingId=${bookingId}`, fees);
  },

  markBooked(id: number, command?: DeliveryBookingMarkBookedCommand) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.markBooked?id=${id}`, command ?? {});
  },
  markCargoReady(id: number, command?: DeliveryBookingMarkCargoReadyCommand) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.markCargoReady?id=${id}`, command ?? {});
  },
  markShipped(id: number, command?: DeliveryBookingMarkShippedCommand) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.markShipped?id=${id}`, command ?? {});
  },
  markDelivered(id: number, command?: DeliveryBookingMarkDeliveredCommand) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.markDelivered?id=${id}`, command ?? {});
  },
  cancelBooked(id: number) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.cancelBooked?id=${id}`);
  },
  cancelCargoReady(id: number) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.cancelCargoReady?id=${id}`);
  },
  cancelShipped(id: number) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.cancelShipped?id=${id}`);
  },
  cancelDelivered(id: number) {
    return http.post<DeliveryBookingDto>(`deliveryBooking.cancelDelivered?id=${id}`);
  },
  markStocked(bulkShipmentId: number, isStocked: boolean) {
    return http.post(`deliveryBooking.markStocked?bulkShipmentId=${bulkShipmentId}&isStocked=${isStocked}`);
  },
};

export default deliveryBookingApi;
