import client from "@/framework/util/apiClient.ts";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { PaymentRequestQuery } from "@/application/model/query/PaymentRequestQuery";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import type { ProductionSettlementDto } from "@/application/model/dto/ProductionSettlementDto";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const paymentRequestApi = {
  query(params: PaymentRequestQuery, page: PageQuery) {
    return client.get<PageResult<PaymentRequestDto>>("paymentRequest.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<PaymentRequestDto>("paymentRequest.getById", { id });
  },

  create(biz: string, companyId: number, payeeId: number, currency: string, paymentMethod: string) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.create?biz=${biz}&companyId=${companyId}&payeeId=${payeeId}&currency=${currency}&paymentMethod=${paymentMethod}`
    );
  },

  save(dto: PaymentRequestDto) {
    return client.post<PaymentRequestDto>("paymentRequest.save", dto);
  },

  submit(id: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.revoke?id=${id}`);
  },

  confirmPayment(id: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.confirmPayment?id=${id}`);
  },

  delete(id: number) {
    return client.post(`paymentRequest.delete?id=${id}`);
  },

  listAvailableMaterialSettlements(paymentRequestId: number) {
    return client.get<MaterialPurchaseSettlementDto[]>("paymentRequest.listAvailableMaterialSettlements", {
      paymentRequestId,
    });
  },

  listAvailableProductionSettlements(paymentRequestId: number) {
    return client.get<ProductionSettlementDto[]>("paymentRequest.listAvailableProductionSettlements", {
      paymentRequestId,
    });
  },

  addMaterialSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addMaterialSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },

  addProductionSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addProductionSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },

  removeMaterialSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeMaterialSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },

  removeProductionSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeProductionSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },
};

export default paymentRequestApi;