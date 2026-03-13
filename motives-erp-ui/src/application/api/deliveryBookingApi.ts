import client from "@/framework/util/apiClient.ts";
import type { DeliveryBookingDto } from "@/application/model/dto/DeliveryBookingDto"
import type { DeliveryBookingQuery } from "@/application/model/query/DeliveryBookingQuery"
import type { DeliveryBookingCreateCommand } from "@/application/model/command/DeliveryBookingCreateCommand"
import type { DeliveryRequestDto } from "@/application/model/dto/DeliveryRequestDto"
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto"
import type { MaterialPurchaseShipmentDto } from "@/application/model/dto/MaterialPurchaseShipmentDto"
import type { DeliveryBookingFeeDto } from "@/application/model/dto/DeliveryBookingFeeDto"
import type { DeliveryBookingMarkBookedCommand } from "@/application/model/command/DeliveryBookingMarkBookedCommand"
import type { DeliveryBookingMarkCargoReadyCommand } from "@/application/model/command/DeliveryBookingMarkCargoReadyCommand"
import type { DeliveryBookingMarkShippedCommand } from "@/application/model/command/DeliveryBookingMarkShippedCommand"
import type { DeliveryBookingMarkDeliveredCommand } from "@/application/model/command/DeliveryBookingMarkDeliveredCommand"
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";

const deliveryBookingApi = {
  query(params: DeliveryBookingQuery, page: PageQuery) {
    return client.get<PageResult<DeliveryBookingDto>>("deliveryBooking.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<DeliveryBookingDto>(`deliveryBooking.getById?id=${id}`);
  },

  create(command: DeliveryBookingCreateCommand) {
    return client.post<DeliveryBookingDto>("deliveryBooking.create", command);
  },

  save(dto: DeliveryBookingDto) {
    return client.post<DeliveryBookingDto>("deliveryBooking.save", dto);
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
    return client.get<BulkShipmentDto[]>(`deliveryBooking.listBulkShipments?bookingId=${bookingId}`);
  },

  listMaterialShipments(bookingId: number) {
    return client.get<MaterialPurchaseShipmentDto[]>(`deliveryBooking.listMaterialShipments?bookingId=${bookingId}`);
  },

  updateFees(bookingId: number, fees: DeliveryBookingFeeDto[]) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.updateFees?bookingId=${bookingId}`, fees);
  },

  markBooked(id: number, command?: DeliveryBookingMarkBookedCommand) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.markBooked?id=${id}`, command ?? {});
  },
  markCargoReady(id: number, command?: DeliveryBookingMarkCargoReadyCommand) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.markCargoReady?id=${id}`, command ?? {});
  },
  markShipped(id: number, command?: DeliveryBookingMarkShippedCommand) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.markShipped?id=${id}`, command ?? {});
  },
  markDelivered(id: number, command?: DeliveryBookingMarkDeliveredCommand) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.markDelivered?id=${id}`, command ?? {});
  },
  cancelBooked(id: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.cancelBooked?id=${id}`);
  },
  cancelCargoReady(id: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.cancelCargoReady?id=${id}`);
  },
  cancelShipped(id: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.cancelShipped?id=${id}`);
  },
  cancelDelivered(id: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.cancelDelivered?id=${id}`);
  },
  markStocked(bulkShipmentId: number, isStocked: boolean) {
    return client.post(`deliveryBooking.markStocked?bulkShipmentId=${bulkShipmentId}&isStocked=${isStocked}`);
  },
  markMaterialShipmentStocked(materialPurchaseShipmentId: number, isStocked: boolean) {
    return client.post(`deliveryBooking.markMaterialShipmentStocked?materialPurchaseShipmentId=${materialPurchaseShipmentId}&isStocked=${isStocked}`);
  },

  updateBulkShipmentEmlItemNo(bulkShipmentId: number, emlHeadId?: number, emlItemNo?: number) {
    const head = emlHeadId ?? '';
    const item = emlItemNo ?? '';
    return client.post(`deliveryBooking.updateBulkShipmentEmlItemNo?bulkShipmentId=${bulkShipmentId}&emlHeadId=${head}&emlItemNo=${item}`);
  },

  updateMaterialShipmentEmlItemNo(materialPurchaseShipmentId: number, emlHeadId?: number, emlItemNo?: number, splitLabel?: string) {
    const head = emlHeadId ?? '';
    const item = emlItemNo ?? '';
    const label = encodeURIComponent(splitLabel ?? '');
    return client.post(`deliveryBooking.updateMaterialShipmentEmlItemNo?materialPurchaseShipmentId=${materialPurchaseShipmentId}&emlHeadId=${head}&emlItemNo=${item}&splitLabel=${label}`);
  },
};

export default deliveryBookingApi;
