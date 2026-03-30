import client from "@/framework/util/apiClient.ts";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import type { MaterialPurchaseSettlementPickReceiptItemDto } from "@/application/model/dto/MaterialPurchaseSettlementPickReceiptItemDto";
import type { MaterialPurchaseSettlementInvoiceMatchReceiptItemDto } from "@/application/model/dto/MaterialPurchaseSettlementInvoiceMatchReceiptItemDto";
import type { MaterialPurchaseSettlementPickReceiptItemQuery } from "@/application/model/query/MaterialPurchaseSettlementPickReceiptItemQuery";
import type { MaterialPurchaseSettlementQuery } from "@/application/model/query/MaterialPurchaseSettlementQuery";
import type { MaterialPurchaseReceiptItemDto } from "@/application/model/dto/MaterialPurchaseReceiptItemDto";
import type { MaterialPurchaseSettlementFeeDto } from "@/application/model/dto/MaterialPurchaseSettlementFeeDto";
import type { MaterialPurchaseReceiptDto } from "@/application/model/dto/MaterialPurchaseReceiptDto";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const materialPurchaseSettlementApi = {
  query(params: MaterialPurchaseSettlementQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseSettlementDto>>("materialPurchaseSettlement.query", { ...params, ...page });
  },

  queryPickReceiptItems(params: MaterialPurchaseSettlementPickReceiptItemQuery, page: PageQuery) {
    return client.get<PageResult<MaterialPurchaseSettlementPickReceiptItemDto>>("materialPurchaseSettlement.queryPickReceiptItems", {
      ...params,
      ...page,
    });
  },

  getById(id: number) {
    return client.get<MaterialPurchaseSettlementDto>("materialPurchaseSettlement.getById", { id });
  },

  create(contractId: number) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.create?contractId=${contractId}`);
  },

  save(dto: MaterialPurchaseSettlementDto) {
    return client.post<MaterialPurchaseSettlementDto>("materialPurchaseSettlement.save", dto);
  },

  delete(id: number) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.delete?id=${id}`);
  },

  availableReceipts(contractId: number) {
    return client.get<MaterialPurchaseReceiptDto[]>("materialPurchaseSettlement.availableReceipts", { contractId });
  },

  listAvailableReceipts(contractId: number) {
    return client.get<MaterialPurchaseReceiptDto[]>("materialPurchaseSettlement.listAvailableReceipts", { contractId });
  },

  listBoundReceiptItems(settlementId: number) {
    return client.get<MaterialPurchaseReceiptItemDto[]>("materialPurchaseSettlement.listBoundReceiptItems", { settlementId });
  },

  addReceipts(id: number, receiptIds: number[]) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.addReceipts?settlementId=${id}`, receiptIds);
  },

  removeReceipt(id: number, receiptId: number) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.removeReceipt?settlementId=${id}&receiptId=${receiptId}`);
  },

  updateItems(id: number, items: MaterialPurchaseReceiptItemDto[]) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.updateItems?id=${id}`, items);
  },

  invoiceMatchReceiptItems(id: number) {
    return client.get<MaterialPurchaseSettlementInvoiceMatchReceiptItemDto[]>("materialPurchaseSettlement.invoiceMatchReceiptItems", { id });
  },

  selectContractFees(id: number, contractFeeIds: number[]) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.selectContractFees?id=${id}`, contractFeeIds);
  },

  addFee(id: number, fee: MaterialPurchaseSettlementFeeDto) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.addFee?id=${id}`, fee);
  },

  updateFee(id: number, fee: MaterialPurchaseSettlementFeeDto) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.updateFee?id=${id}`, fee);
  },

  removeFee(id: number, feeId: number) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.removeFee?id=${id}&feeId=${feeId}`);
  },

  updateItemFees(settlementId: number, itemId: number, fees: MaterialPurchaseSettlementFeeDto[]) {
    return client.post<MaterialPurchaseSettlementDto>(
      `materialPurchaseSettlement.updateItemFees?settlementId=${settlementId}&itemId=${itemId}`,
      fees
    );
  },

  submit(id: number) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<MaterialPurchaseSettlementDto>(`materialPurchaseSettlement.revoke?id=${id}`);
  },
};

export default materialPurchaseSettlementApi;