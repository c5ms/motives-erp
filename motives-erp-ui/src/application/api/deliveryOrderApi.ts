import http from "@/application/common/http.ts";
import type DeliveryOrderDto from "@/application/model/dto/DeliveryOrderDto.ts";
import type DeliveryOrderQuery from "@/application/model/query/DeliveryOrderQuery.ts";
import type DeliveryOrderCreateCommand from "@/application/model/command/DeliveryOrderCreateCommand.ts";
import type DeliveryOrderItemDto from "@/application/model/dto/DeliveryOrderItemDto.ts";
import type DeliveryOrderBudgetDto from "@/application/model/dto/DeliveryOrderBudgetDto.ts";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type DeliveryRequestDto from "@/application/model/dto/DeliveryRequestDto.ts";
import type PageQuery from "@/framework/model/PageQuery.ts";
import type PageResult from "@/framework/model/PageResult.ts";

const deliveryOrderApi = {
  create(command: DeliveryOrderCreateCommand) {
    return http.post<DeliveryOrderDto>("deliveryOrder.create", command);
  },

  save(dto: DeliveryOrderDto) {
    return http.post<DeliveryOrderDto>("deliveryOrder.save", dto);
  },

  getById(id: number) {
    return http.get<DeliveryOrderDto>(`deliveryOrder.getById?id=${id}`);
  },

  query(query: DeliveryOrderQuery, page: PageQuery) {
    return http.get<PageResult<DeliveryOrderDto>>("deliveryOrder.query", {...query, ...page});
  },

  submit(id: number) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.revoke?id=${id}`);
  },

  markBooked(id: number) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.markBooked?id=${id}`);
  },

  markCargoReady(id: number) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.markCargoReady?id=${id}`);
  },

  markShipped(id: number) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.markShipped?id=${id}`);
  },

  markDelivered(id: number) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.markDelivered?id=${id}`);
  },

  addItem(orderId: number) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.addItem?orderId=${orderId}`);
  },

  listAvailableBulkShipments(orderId: number) {
    return http.get<BulkShipmentDto[]>(`deliveryOrder.listAvailableBulkShipments?orderId=${orderId}`);
  },

  addBulkShipments(orderId: number, bulkShipmentIds: number[]) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.addBulkShipments?orderId=${orderId}`, bulkShipmentIds);
  },

  listAvailableDeliveryRequests(orderId: number) {
    return http.get<DeliveryRequestDto[]>(`deliveryOrder.listAvailableDeliveryRequests?orderId=${orderId}`);
  },

  addDeliveryRequests(orderId: number, deliveryRequestIds: number[]) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.addDeliveryRequests?orderId=${orderId}`, deliveryRequestIds);
  },

  removeItems(orderId: number, itemIds: number[]) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.removeItems?orderId=${orderId}`, itemIds);
  },

  updateItems(orderId: number, itemDtos: DeliveryOrderItemDto[]) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.updateItems?orderId=${orderId}`, itemDtos);
  },

  updateBudgets(orderId: number, budgetDtos: DeliveryOrderBudgetDto[]) {
    return http.post<DeliveryOrderDto>(`deliveryOrder.updateBudgets?orderId=${orderId}`, budgetDtos);
  },

  delete(id: number) {
    return http.post<void>(`deliveryOrder.delete?id=${id}`);
  },
};

export default deliveryOrderApi;
