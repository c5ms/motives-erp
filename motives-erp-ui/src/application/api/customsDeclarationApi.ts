import client from '@/framework/util/apiClient.ts';
import type { CustomsDeclarationDto } from '@/application/model/dto/CustomsDeclarationDto';
import type { CustomsDeclarationQuery } from '@/application/model/query/CustomsDeclarationQuery';
import type { CusDeclareGoodDto } from '@/application/model/dto/CusDeclareGoodDto';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export interface CustomsDeclarationFileDto {
  id: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customsDeclarationId?: number;
  goodType?: 'MATERIAL' | 'BULK';
  groupInvoiceNo?: string;
  groupSplitLabel?: string;
  groupEmlHeadId?: number;
  groupEmlNo?: string;
  remark?: string;
  invoiceNo?: string;
}

const customsDeclarationApi = {
  query(params: CustomsDeclarationQuery, page: PageQuery) {
    return client.get<PageResult<CustomsDeclarationDto>>('customsDeclaration.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<CustomsDeclarationDto>(`customsDeclaration.getById?id=${id}`);
  },

  create(dto: CustomsDeclarationDto) {
    return client.post<CustomsDeclarationDto>('customsDeclaration.create', dto);
  },

  save(dto: CustomsDeclarationDto) {
    return client.post<CustomsDeclarationDto>('customsDeclaration.save', dto);
  },

  delete(id: number) {
    return client.post(`customsDeclaration.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<CustomsDeclarationDto>(`customsDeclaration.submit?id=${id}`);
  },

  addDeliveryRequests(declarationId: number, deliveryRequestIds: number[]) {
    return client.post<CustomsDeclarationDto>(`customsDeclaration.addDeliveryRequests?declarationId=${declarationId}`, deliveryRequestIds);
  },

  removeDeliveryRequest(declarationId: number, requestId: number) {
    return client.post<CustomsDeclarationDto>(`customsDeclaration.removeDeliveryRequest?declarationId=${declarationId}&requestId=${requestId}`);
  },

  listBoundDeliveryRequests(declarationId: number) {
    return client.get<DeliveryRequestDto[]>(`customsDeclaration.listBoundDeliveryRequests?declarationId=${declarationId}`);
  },

  listAvailableDeliveryRequests(declarationId: number) {
    return client.get<DeliveryRequestDto[]>(`customsDeclaration.listAvailableDeliveryRequests?declarationId=${declarationId}`);
  },

  listBulkShipments(declarationId: number) {
    return client.get<BulkShipmentDto[]>(`customsDeclaration.listBulkShipments?declarationId=${declarationId}`);
  },

  listMaterialShipments(declarationId: number) {
    return client.get<MaterialShipmentDto[]>(`customsDeclaration.listMaterialShipments?declarationId=${declarationId}`);
  },

  generateDocuments(declarationId: number) {
    return client.post<CustomsDeclarationFileDto[]>(`customsDeclaration.generateDocuments?declarationId=${declarationId}`);
  },

  listDocuments(declarationId: number) {
    return client.get<CustomsDeclarationFileDto[]>(`customsDeclaration.listDocuments?declarationId=${declarationId}`);
  },

  exportDocument(fileId: number) {
    return client.download(`customsDeclaration.exportDocument?fileId=${fileId}`);
  },

  listDeclarationGoods(fileId: number) {
    return client.get<CusDeclareGoodDto[]>(`customsDeclaration.listDeclarationGoods?fileId=${fileId}`);
  },

  updateDeclarationElements(
    commands: {
      cusDeclareGoodId: number;
      hsCode?: string;
      declarationName?: string;
      declarationElement?: string;
      stuff?: string;
      goodsSpec?: string;
      goodsModel?: string;
      goodsBrand?: string;
      unit?: string;
      domesticSource?: string;
      type: string;
      styleId?: number;
      materialId?: number;
    }[],
  ) {
    return client.post('customsDeclaration.updateDeclarationElements', commands);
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
    }[];
  }) {
    return client.post('customsDeclaration.updateCustomsInfo', command);
  },
};

export default customsDeclarationApi;