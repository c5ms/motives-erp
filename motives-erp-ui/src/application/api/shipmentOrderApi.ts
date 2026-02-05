import http from "@/application/common/http.ts";
import type ShipmentOrderDto from "@/application/model/dto/ShipmentOrderDto.ts";
import type ShipmentOrderQuery from "@/application/model/query/ShipmentOrderQuery.ts";
import type ShipmentOrderCreateCommand from "@/application/model/command/ShipmentOrderCreateCommand.ts";
import type ShipmentOrderItemDto from "@/application/model/dto/ShipmentOrderItemDto.ts";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type PageQuery from "@/framework/model/PageQuery.ts";
import type PageResult from "@/framework/model/PageResult.ts";

const shipmentOrderApi = {
  create(command: ShipmentOrderCreateCommand) {
    return http.post<ShipmentOrderDto>("shipmentOrder.create", command);
  },

  save(dto: ShipmentOrderDto) {
    return http.post<ShipmentOrderDto>("shipmentOrder.save", dto);
  },

  getById(id: number) {
    return http.get<ShipmentOrderDto>(`shipmentOrder.getById?id=${id}`);
  },

  query(query: ShipmentOrderQuery, page: PageQuery) {
    return http.get<PageResult<ShipmentOrderDto>>("shipmentOrder.query", {...query, ...page});
  },

  submit(id: number) {
    return http.post<ShipmentOrderDto>(`shipmentOrder.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<ShipmentOrderDto>(`shipmentOrder.revoke?id=${id}`);
  },

  addItem(orderId: number) {
    return http.post<ShipmentOrderDto>(`shipmentOrder.addItem?orderId=${orderId}`);
  },

  listAvailableBulkShipments(orderId: number) {
    return http.get<BulkShipmentDto[]>(`shipmentOrder.listAvailableBulkShipments?orderId=${orderId}`);
  },

  addBulkShipments(orderId: number, bulkShipmentIds: number[]) {
    return http.post<ShipmentOrderDto>(`shipmentOrder.addBulkShipments?orderId=${orderId}`, bulkShipmentIds);
  },

  removeItems(orderId: number, itemIds: number[]) {
    return http.post<ShipmentOrderDto>(`shipmentOrder.removeItems?orderId=${orderId}`, itemIds);
  },

  updateItems(orderId: number, itemDtos: ShipmentOrderItemDto[]) {
    return http.post<ShipmentOrderDto>(`shipmentOrder.updateItems?orderId=${orderId}`, itemDtos);
  },

  delete(id: number) {
    return http.post<void>(`shipmentOrder.delete?id=${id}`);
  },
};

export default shipmentOrderApi;
