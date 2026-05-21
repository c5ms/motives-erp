import client from '@/framework/util/apiClient.ts';
import type { CustomsAcceptanceDto } from '@/application/model/dto/CustomsAcceptanceDto';
import type { CustomsAcceptanceQuery } from '@/application/model/query/CustomsAcceptanceQuery';
import type { CustomsAcceptancePreviewDto } from '@/application/model/dto/CustomsAcceptancePreviewDto';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import type { UpdateMaterialCustomsCommand } from '@/application/model/command/UpdateMaterialCustomsCommand';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export interface CustomsAcceptanceFileDto {
  id: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customsAcceptanceId?: number;
  goodType?: 'MATERIAL' | 'BULK';
  groupInvoiceNo?: string;
  groupSplitLabel?: string;
  groupEmlHeadId?: number;
  groupEmlNo?: string;
  remark?: string;
  invoiceNo?: string;
}

const customsAcceptanceApi = {
  query(params: CustomsAcceptanceQuery, page: PageQuery) {
    return client.get<PageResult<CustomsAcceptanceDto>>('customsAcceptance.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<CustomsAcceptanceDto>(`customsAcceptance.getById?id=${id}`);
  },

  create(dto: CustomsAcceptanceDto) {
    return client.post<CustomsAcceptanceDto>('customsAcceptance.create', dto);
  },

  save(dto: CustomsAcceptanceDto) {
    return client.post<CustomsAcceptanceDto>('customsAcceptance.save', dto);
  },

  delete(id: number) {
    return client.post(`customsAcceptance.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<CustomsAcceptanceDto>(`customsAcceptance.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<CustomsAcceptanceDto>(`customsAcceptance.revoke?id=${id}`);
  },

  addShipmentOrders(acceptanceId: number, shipmentOrderIds: number[]) {
    return client.post<CustomsAcceptanceDto>(`customsAcceptance.addShipmentOrders?acceptanceId=${acceptanceId}`, shipmentOrderIds);
  },

  removeShipmentOrder(acceptanceId: number, orderId: number) {
    return client.post<CustomsAcceptanceDto>(`customsAcceptance.removeShipmentOrder?acceptanceId=${acceptanceId}&orderId=${orderId}`);
  },

  listBoundShipmentOrders(acceptanceId: number) {
    return client.get<ShipmentOrderDto[]>(`customsAcceptance.listBoundShipmentOrders?acceptanceId=${acceptanceId}`);
  },

  listAvailableShipmentOrders(acceptanceId: number) {
    return client.get<ShipmentOrderDto[]>(`customsAcceptance.listAvailableShipmentOrders?acceptanceId=${acceptanceId}`);
  },

  listBulkShipments(acceptanceId: number) {
    return client.get<BulkShipmentDto[]>(`customsAcceptance.listBulkShipments?acceptanceId=${acceptanceId}`);
  },

  listMaterialShipments(acceptanceId: number) {
    return client.get<MaterialShipmentDto[]>(`customsAcceptance.listMaterialShipments?acceptanceId=${acceptanceId}`);
  },

  previewDocuments(acceptanceId: number) {
    return client.get<CustomsAcceptancePreviewDto[]>(`customsAcceptance.previewDocuments?acceptanceId=${acceptanceId}`);
  },

  generateDocuments(acceptanceId: number) {
    return client.post<CustomsAcceptanceFileDto[]>(`customsAcceptance.generateDocuments?acceptanceId=${acceptanceId}`);
  },

  listDocuments(acceptanceId: number) {
    return client.get<CustomsAcceptanceFileDto[]>(`customsAcceptance.listDocuments?acceptanceId=${acceptanceId}`);
  },

  exportDocument(fileId: number) {
    return client.download(`customsAcceptance.exportDocument?fileId=${fileId}`);
  },

  updateCustomsInfo(command: {
    bulkShipments?: {
      id: number;
      itemNo?: number;
      emlHeadId?: number;
      emlItemNo?: number;
    }[];
    materialShipments?: {
      id: number;
      itemNo?: number;
      emlHeadId?: number;
      emlItemNo?: number;
      splitLabel?: string;
      brand?: string;
      inlandOrigin?: string;
    }[];
  }) {
    return client.post('customsAcceptance.updateCustomsInfo', command);
  },

  listMaterials(acceptanceId: number) {
    return client.get<MaterialDto[]>(`customsAcceptance.listMaterials?acceptanceId=${acceptanceId}`);
  },

  updateMaterialCustomsInfo(acceptanceId: number, commands: UpdateMaterialCustomsCommand[]) {
    return client.post(`customsAcceptance.updateMaterialCustomsInfo?acceptanceId=${acceptanceId}`, commands);
  },
};

export default customsAcceptanceApi;