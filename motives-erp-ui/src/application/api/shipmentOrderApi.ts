import client from '@/framework/util/apiClient.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderQuery } from '@/application/model/query/ShipmentOrderQuery';
import type { MaterialPackingDto } from '@/application/model/dto/MaterialPackingDto';
import type { ShipmentFeeDto } from '@/application/model/dto/ShipmentFeeDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { AddMaterialFromContractCommand } from '@/application/model/command/AddMaterialFromContractCommand';
import type { AddMaterialFromImportCommand } from '@/application/model/command/AddMaterialFromImportCommand';
import type { UpdateMaterialShipmentCommand } from '@/application/model/command/UpdateMaterialShipmentCommand';
import type { AvailableImportDto } from '@/application/model/dto/AvailableImportDto';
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

  saveGoods(orderId: number, goods: MaterialPackingDto[]) {
    return client.post<ShipmentOrderDto>(`shipmentOrder.saveGoods?orderId=${orderId}`, goods);
  },

  deleteGoods(orderId: number, goodIds: number[]) {
    return client.post<void>(`shipmentOrder.deleteGoods?orderId=${orderId}`, goodIds);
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

  addMaterialsFromContract(command: AddMaterialFromContractCommand) {
    return client.post<MaterialShipmentDto[]>('shipmentOrder.addMaterialsFromContract', command);
  },

  listAvailableMaterialImports() {
    return client.get<AvailableImportDto[]>('shipmentOrder.listAvailableMaterialImports');
  },

  addMaterialsFromImport(command: AddMaterialFromImportCommand) {
    return client.post<MaterialShipmentDto[]>('shipmentOrder.addMaterialsFromImport', command);
  },

  removeMaterial(materialShipmentId: number) {
    return client.post<void>(`shipmentOrder.removeMaterial?materialShipmentId=${materialShipmentId}`);
  },

  listMaterials(shipmentOrderId: number) {
    return client.get<MaterialShipmentDto[]>(`shipmentOrder.listMaterials?shipmentOrderId=${shipmentOrderId}`);
  },

  updateMaterialExports(command: UpdateMaterialShipmentCommand) {
    return client.post<MaterialShipmentDto>('shipmentOrder.updateMaterialExports', command);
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

  generateReceipts(id: number) {
    return client.post<MaterialReceiptDto[]>(`shipmentOrder.generateReceipts?id=${id}`);
  },
};

export default shipmentOrderApi;
