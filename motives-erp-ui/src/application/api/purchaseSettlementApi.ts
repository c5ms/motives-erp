import client from '@/framework/util/apiClient.ts';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';
import type { PurchaseSettlementPickReceiptItemDto } from '@/application/model/dto/PurchaseSettlementPickReceiptItemDto';
import type { PurchaseSettlementInvoiceMatchReceiptItemDto } from '@/application/model/dto/PurchaseSettlementInvoiceMatchReceiptItemDto';
import type { PurchaseSettlementPickReceiptItemQuery } from '@/application/model/query/PurchaseSettlementPickReceiptItemQuery';
import type { PurchaseSettlementQuery } from '@/application/model/query/PurchaseSettlementQuery';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { PurchaseSettlementFeeDto } from '@/application/model/dto/PurchaseSettlementFeeDto';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto';
import type { PurchaseSettlementItemSettleCommand } from '@/application/model/command/PurchaseSettlementItemSettleCommand';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const purchaseSettlementApi = {
  query(params: PurchaseSettlementQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseSettlementDto>>('purchaseSettlement.query', { ...params, ...page });
  },

  queryPickBatches(params: PurchaseSettlementPickReceiptItemQuery, page: PageQuery) {
    return client.get<PageResult<PurchaseSettlementPickReceiptItemDto>>('purchaseSettlement.queryPickBatches', {
      ...params,
      ...page,
    });
  },

  getById(id: number) {
    return client.get<PurchaseSettlementDto>('purchaseSettlement.getById', { id });
  },

  create(contractId: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.create?contractId=${contractId}`);
  },

  save(dto: PurchaseSettlementDto) {
    return client.post<PurchaseSettlementDto>('purchaseSettlement.save', dto);
  },

  delete(id: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.delete?id=${id}`);
  },

  availableReceipts(contractId: number) {
    return client.get<MaterialReceiptDto[]>('purchaseSettlement.availableReceipts', { contractId });
  },

  listAvailableReceipts(contractId: number) {
    return client.get<MaterialReceiptDto[]>('purchaseSettlement.listAvailableReceipts', { contractId });
  },

  getReceipts(settlementId: number) {
    return client.get<MaterialReceiptDto[]>('purchaseSettlement.getReceipts', { settlementId });
  },

  listBoundBatches(settlementId: number) {
    return client.get<MaterialBatchDto[]>('purchaseSettlement.listBoundBatches', { settlementId });
  },

  addReceipts(id: number, receiptIds: number[]) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.addReceipts?settlementId=${id}`, receiptIds);
  },

  removeReceipt(id: number, receiptId: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.removeReceipt?settlementId=${id}&receiptId=${receiptId}`);
  },

  settleItems(id: number, command: PurchaseSettlementItemSettleCommand) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.settleItems?id=${id}`, command);
  },

  invoiceMatchBatches(id: number) {
    return client.get<PurchaseSettlementInvoiceMatchReceiptItemDto[]>('purchaseSettlement.invoiceMatchBatches', { id });
  },

  selectContractFees(id: number, contractFeeIds: number[]) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.selectContractFees?id=${id}`, contractFeeIds);
  },

  addFee(id: number, fee: PurchaseSettlementFeeDto) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.addFee?id=${id}`, fee);
  },

  updateFee(id: number, fee: PurchaseSettlementFeeDto) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.updateFee?id=${id}`, fee);
  },

  removeFee(id: number, feeId: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.removeFee?id=${id}&feeId=${feeId}`);
  },

  updateItemFees(settlementId: number, itemId: number, fees: PurchaseSettlementFeeDto[]) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.updateItemFees?settlementId=${settlementId}&itemId=${itemId}`, fees);
  },

  submit(id: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.revoke?id=${id}`);
  },

  listAvailableOtherFees(id: number) {
    return client.get<OtherFeeDto[]>('purchaseSettlement.listAvailableOtherFees', { settlementId: id });
  },

  includeOtherFee(id: number, otherFeeId: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.includeOtherFee?settlementId=${id}&otherFeeId=${otherFeeId}`);
  },

  removeOtherFee(id: number, otherFeeId: number) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.removeOtherFee?settlementId=${id}&otherFeeId=${otherFeeId}`);
  },

  allocateOtherFee(settlementId: number, otherFeeId: number, items: Array<{ materialBatchId: number; amount: number; remark?: string }>) {
    return client.post<PurchaseSettlementDto>(`purchaseSettlement.allocateOtherFee`, { settlementId, otherFeeId, items });
  },
};

export default purchaseSettlementApi;
