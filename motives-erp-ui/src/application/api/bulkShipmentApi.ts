import http from "@/application/common/http.ts";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type BulkShipmentQuery from "@/application/model/query/BulkShipmentQuery.ts";
import type BulkShipmentCreateCommand from "@/application/model/command/BulkShipmentCreateCommand.ts";
import type BulkShipmentItemDto from "@/application/model/dto/BulkShipmentItemDto.ts";
import type PageQuery from "@/framework/model/PageQuery.ts";
import type PageResult from "@/framework/model/PageResult.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type FactoryMaterialRemainDto from "@/application/model/dto/FactoryMaterialRemainDto.ts";

const bulkShipmentApi = {
  create(command: BulkShipmentCreateCommand) {
    return http.post<BulkShipmentDto>("bulkShipment.create", command);
  },

  save(dto: BulkShipmentDto) {
    return http.post<BulkShipmentDto>("bulkShipment.save", dto);
  },

  getById(id: number) {
    return http.get<BulkShipmentDto>(`bulkShipment.getById?id=${id}`);
  },

  query(query: BulkShipmentQuery, page: PageQuery) {
    return http.get<PageResult<BulkShipmentDto>>("bulkShipment.query", {...query, ...page});
  },

  listAvailableSchedules(shipmentId: number) {
    return http.get<ProductionScheduleDto[]>(`bulkShipment.listAvailableSchedules?shipmentId=${shipmentId}`);
  },

  addSchedules(shipmentId: number, scheduleIds: number[]) {
    return http.post<BulkShipmentDto>(`bulkShipment.addSchedules?shipmentId=${shipmentId}`, scheduleIds);
  },

  removeSchedules(shipmentId: number, scheduleIds: number[]) {
    return http.post<BulkShipmentDto>(`bulkShipment.removeSchedules?shipmentId=${shipmentId}`, scheduleIds);
  },

  updateItems(shipmentId: number, itemDtos: BulkShipmentItemDto[]) {
    return http.post<BulkShipmentDto>(`bulkShipment.updateItems?shipmentId=${shipmentId}`, itemDtos);
  },

  delete(id: number) {
    return http.post<void>(`bulkShipment.delete?id=${id}`);
  },

  submit(id: number) {
    return http.post<BulkShipmentDto>(`bulkShipment.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<BulkShipmentDto>(`bulkShipment.revoke?id=${id}`);
  },

  createMaterialRemains(shipmentId: number) {
    return http.post<FactoryMaterialRemainDto[]>(`bulkShipment.createMaterialRemains?shipmentId=${shipmentId}`);
  },
};

export default bulkShipmentApi;

