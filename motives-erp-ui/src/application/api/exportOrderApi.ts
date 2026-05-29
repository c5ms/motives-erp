import client from '@/framework/util/apiClient.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { ExportDocumentsDto } from '@/application/model/dto/ExportDocumentsDto';
import type { ExportOrderQuery } from '@/application/model/query/ExportOrderQuery';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { UpdateMaterialCustomsCommand } from '@/application/model/command/UpdateMaterialCustomsCommand';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const exportOrderApi = {
  getById(id: number) {
    return client.get<ExportOrderDto>(`exportOrder.getById?id=${id}`);
  },

  query(query: ExportOrderQuery, page: PageQuery) {
    return client.get<PageResult<ExportOrderDto>>('exportOrder.query', { ...query, ...page });
  },

  save(dto: ExportOrderDto) {
    return client.post<ExportOrderDto>('exportOrder.save', dto);
  },

  addBulks(orderId: number, bulkShipmentIds: number[]) {
    return client.post<ExportOrderDto>(`exportOrder.addBulks?orderId=${orderId}`, bulkShipmentIds);
  },

  removeBulk(orderId: number, bulkShipmentId: number) {
    return client.post<ExportOrderDto>(`exportOrder.removeBulk?orderId=${orderId}&bulkShipmentId=${bulkShipmentId}`);
  },

  listBulks(orderId: number) {
    return client.get<BulkCostDto[]>(`exportOrder.listBulks?orderId=${orderId}`);
  },

  listAvailableBulkShipments(orderId: number) {
    return client.get<BulkCostDto[]>(`exportOrder.listAvailableBulkShipments?orderId=${orderId}`);
  },

  listMaterials(orderId: number) {
    return client.get<MaterialShipmentDto[]>(`exportOrder.listMaterials?orderId=${orderId}`);
  },

  listCustomsMaterials(orderId: number) {
    return client.get<MaterialDto[]>(`exportOrder.listCustomsMaterials?orderId=${orderId}`);
  },

  listAvailableReceiptItems(orderId: number) {
    return client.get<MaterialBatchDto[]>(`exportOrder.listAvailableReceiptItems?orderId=${orderId}`);
  },

  addMaterials(orderId: number, materialBatchIds: number[]) {
    return client.post<ExportOrderDto>(`exportOrder.addMaterials?orderId=${orderId}`, materialBatchIds);
  },

  removeMaterial(orderId: number, materialShipmentId: number) {
    return client.post<ExportOrderDto>(`exportOrder.removeMaterial?orderId=${orderId}&materialShipmentId=${materialShipmentId}`);
  },

  submit(orderId: number) {
    return client.post<ExportOrderDto>(`exportOrder.submit?orderId=${orderId}`);
  },

  delete(orderId: number) {
    return client.post<void>(`exportOrder.delete?orderId=${orderId}`);
  },

  revoke(orderId: number) {
    return client.post<ExportOrderDto>(`exportOrder.revoke?orderId=${orderId}`);
  },

  updateActualPackingNo(orderId: number, actualPackingNo?: string) {
    const value = actualPackingNo ?? '';
    return client.post<ExportOrderDto>(`exportOrder.updateActualPackingNo?orderId=${orderId}&actualPackingNo=${encodeURIComponent(value)}`);
  },

  recalculatePrices(orderId: number) {
    return client.post<ExportOrderDto>(`exportOrder.recalculatePrices?orderId=${orderId}`);
  },

  listBulkShipments(orderId: number) {
    return client.get<BulkShipmentDto[]>(`exportOrder.listBulkShipments?orderId=${orderId}`);
  },

  updateCustomsInfo(command: {
    bulkShipments?: {
      id: number;
      itemNo?: number;
      emlHeadId?: number;
      emlItemNo?: number;
    }[];
  }) {
    return client.post('exportOrder.updateCustomsInfo', command);
  },

  updateMaterialCustomsInfo(orderId: number, commands: UpdateMaterialCustomsCommand[]) {
    return client.post(`exportOrder.updateMaterialCustomsInfo?orderId=${orderId}`, commands);
  },

  updateMaterialShipments(orderId: number, commands: { id: number; exportQuantity?: number; brand?: string; inlandOrigin?: string; hsCode?: string; totalGrossWeight?: number; totalNetWeight?: number; totalVolume?: number; totalPackages?: number; packagingMethod?: string }[]) {
    return client.post(`exportOrder.updateMaterialShipments?orderId=${orderId}`, commands);
  },

  completeCustoms(orderId: number) {
    return client.post<ExportOrderDto>(`exportOrder.completeCustoms?orderId=${orderId}`);
  },

  allocateFees(id: number) {
    return client.post(`exportOrder.allocateFees?id=${id}`);
  },

  generateDocuments(orderId: number) {
    return client.get<ExportDocumentsDto>(`exportOrder.generateDocuments?orderId=${orderId}`);
  },

  exportDocuments(orderId: number) {
    return client.download(`exportOrder.exportDocuments?orderId=${orderId}`);
  },
};

export default exportOrderApi;
