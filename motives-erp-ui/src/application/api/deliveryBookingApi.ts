import client from '@/framework/util/apiClient.ts';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto';
import type { DeliveryBookingQuery } from '@/application/model/query/DeliveryBookingQuery';
import type { DeliveryBookingCreateCommand } from '@/application/model/command/DeliveryBookingCreateCommand';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { MaterialPurchaseShipmentDto } from '@/application/model/dto/MaterialPurchaseShipmentDto';
import type { DeliveryBookingFeeDto } from '@/application/model/dto/DeliveryBookingFeeDto';
import type { DeliveryBookingMarkBookedCommand } from '@/application/model/command/DeliveryBookingMarkBookedCommand';
import type { DeliveryBookingMarkCargoReadyCommand } from '@/application/model/command/DeliveryBookingMarkCargoReadyCommand';
import type { DeliveryBookingMarkShippedCommand } from '@/application/model/command/DeliveryBookingMarkShippedCommand';
import type { DeliveryBookingMarkDeliveredCommand } from '@/application/model/command/DeliveryBookingMarkDeliveredCommand';
import type { CusDeclareGoodDto } from '@/application/model/dto/CusDeclareGoodDto';
import type { DeclarationElementDto } from '@/application/model/dto/DeclarationElementDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

export interface DeliveryBookingFileDto {
  id: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryBookingId?: number;

  fileId?: number;
  fileName?: string;
  /** 货物类型：MATERIAL=物料，BULK=大货 */
  goodType?: 'MATERIAL' | 'BULK';
  groupInvoiceNo?: string;
  groupSplitLabel?: string;
  groupEmlHeadId?: number;
  groupEmlNo?: string;
  remark?: string;

  invoiceNo?: string;
  currency?: string;
  amount?: string;
  buyerName?: string;
  sellerName?: string;

  packingNo?: string;
  packageQuantity?: number;
  totalGrossWeight?: string;
  totalNetWeight?: string;
  totalVolume?: string;

  contractNo?: string;
  signedAt?: string;

  declarationNo?: string;
  declarationDate?: string;
  customsOffice?: string;
  declaredAmount?: string;
}

export interface DeliveryBookingFeeAllocationDto {
  id: number;
  deliveryBookingId?: number;
  deliveryBookingFeeId?: number;
  feeType?: string;
  bulkShipmentId?: number;
  materialPurchaseShipmentId?: number;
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

  submit(id: number, force: boolean = false) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.submit?id=${id}&force=${force}`);
  },

  checkBeforeSubmit(id: number) {
    return client.get<MarkupCoefficientChangeCheckResult>(`deliveryBooking.checkBeforeSubmit?id=${id}`);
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

  /** 订舱单据列表 */
  listDocuments(bookingId: number) {
    return client.get<DeliveryBookingFileDto[]>(`deliveryBooking.listDocuments?bookingId=${bookingId}`);
  },

  /** 生成订舱单据 */
  generateDocuments(bookingId: number) {
    return client.post<DeliveryBookingFileDto[]>(`deliveryBooking.generateDocuments?bookingId=${bookingId}`);
  },

  /** 导出订舱单据 */
  exportDocument(id: number) {
    return client.download(`deliveryBooking.exportDocument?id=${id}`);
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
  markMaterialShipmentStocked(materialPurchaseShipmentId: number, isStocked: boolean) {
    return client.post(`deliveryBooking.markMaterialShipmentStocked?materialPurchaseShipmentId=${materialPurchaseShipmentId}&isStocked=${isStocked}`);
  },

  updateBulkShipmentEmlItemNo(bulkShipmentId: number, emlHeadId?: number, emlItemNo?: number, itemNo?: number) {
    const head = emlHeadId ?? '';
    const item = emlItemNo ?? '';
    const bookingItem = itemNo ?? '';
    return client.post(`deliveryBooking.updateBulkShipmentEmlItemNo?bulkShipmentId=${bulkShipmentId}&emlHeadId=${head}&emlItemNo=${item}&itemNo=${bookingItem}`);
  },

  updateMaterialShipmentEmlItemNo(materialPurchaseShipmentId: number, emlHeadId?: number, emlItemNo?: number, splitLabel?: string, itemNo?: number) {
    const head = emlHeadId ?? '';
    const item = emlItemNo ?? '';
    const bookingItem = itemNo ?? '';
    const label = encodeURIComponent(splitLabel ?? '');
    return client.post(`deliveryBooking.updateMaterialShipmentEmlItemNo?materialPurchaseShipmentId=${materialPurchaseShipmentId}&emlHeadId=${head}&emlItemNo=${item}&splitLabel=${label}&itemNo=${bookingItem}`);
  },

  listDeclarationGoods(bookingFileId: number) {
    return client.get<CusDeclareGoodDto[]>(`deliveryBooking.listDeclarationGoods?bookingFileId=${bookingFileId}`);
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
    return client.post('deliveryBooking.updateDeclarationElements', commands);
  },

  getLatestDeclarationElementTemplate(type: string, styleId?: number, materialId?: number) {
    const style = styleId ?? '';
    const material = materialId ?? '';
    return client.get<DeclarationElementDto>(`deliveryBooking.getLatestDeclarationElementTemplate?type=${type}&styleId=${style}&materialId=${material}`);
  },

  allocateShippingCost(bookingId: number) {
    return client.post<DeliveryBookingDto>(`deliveryBooking.allocateShippingCost?bookingId=${bookingId}`);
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
