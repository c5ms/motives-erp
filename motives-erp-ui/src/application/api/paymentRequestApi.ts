import client from "@/framework/util/apiClient.ts";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { PaymentRequestQuery } from "@/application/model/query/PaymentRequestQuery";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import type { ProductionSettlementDto } from "@/application/model/dto/ProductionSettlementDto";
import type { DeliveryBookingSettlementDto } from "@/application/model/dto/DeliveryBookingSettlementDto";
import type { MaterialPurchaseContractDto } from "@/application/model/dto/MaterialPurchaseContractDto";
import type { ProductionContractDto } from "@/application/model/dto/ProductionContractDto";
import type { PaymentRequestContractAdvanceGroupDto } from "@/application/model/dto/PaymentRequestContractAdvanceGroupDto";
import type { LogisticsBillRequestDto } from "@/application/model/dto/LogisticsBillRequestDto";
import type { LogisticsBillRequestDeptDto } from "@/application/model/dto/LogisticsBillRequestDeptDto";
import type { OtherFeeSimpleDto } from "@/application/model/dto/OtherFeeSimpleDto";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const paymentRequestApi = {
  query(params: PaymentRequestQuery, page: PageQuery) {
    return client.get<PageResult<PaymentRequestDto>>("paymentRequest.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<PaymentRequestDto>("paymentRequest.getById", { id });
  },

  create(biz: string, companyId: number, payeeId: number, currency: string, paymentMethod: string, payeeType?: string) {
    let url = `paymentRequest.create?biz=${biz}&companyId=${companyId}&payeeId=${payeeId}&currency=${currency}&paymentMethod=${paymentMethod}`;
    if (payeeType) {
      url += `&payeeType=${payeeType}`;
    }
    return client.post<PaymentRequestDto>(url);
  },

  createAdvancePayment(biz: string, contractId: number, amount: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.createAdvancePayment?biz=${biz}&contractId=${contractId}&amount=${amount}`
    );
  },

  listAvailableContractsForPurchaseAdvance() {
    return client.get<MaterialPurchaseContractDto[]>("paymentRequest.listAvailableContractsForPurchaseAdvance");
  },

  listAvailableContractsForProductionAdvance() {
    return client.get<ProductionContractDto[]>("paymentRequest.listAvailableContractsForProductionAdvance");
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

  listContractAdvanceGroups(paymentRequestId: number) {
    return client.get<PaymentRequestContractAdvanceGroupDto[]>("paymentRequest.listContractAdvanceGroups", {
      paymentRequestId,
    });
  },

  saveAdvanceOffsets(paymentRequestId: number, items: Array<{ advancePaymentRequestId: number; amount: number }>) {
    return client.post<PaymentRequestDto>(`paymentRequest.saveAdvanceOffsets?paymentRequestId=${paymentRequestId}`, items);
  },

  autoAllocateAdvanceOffsets(paymentRequestId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.autoAllocateAdvanceOffsets?paymentRequestId=${paymentRequestId}`);
  },

  listAvailableLogisticsBillRequests() {
    return client.get<LogisticsBillRequestDto[]>("paymentRequest.listAvailableLogisticsBillRequests");
  },

  listBoundLogisticsBillRequests(paymentRequestId: number) {
    return client.get<LogisticsBillRequestDto[]>("paymentRequest.listBoundLogisticsBillRequests", { paymentRequestId });
  },

  addLogisticsBillRequest(paymentRequestId: number, logisticsBillRequestId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addLogisticsBillRequest?paymentRequestId=${paymentRequestId}&logisticsBillRequestId=${logisticsBillRequestId}`
    );
  },

  removeLogisticsBillRequest(paymentRequestId: number, logisticsBillRequestId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeLogisticsBillRequest?paymentRequestId=${paymentRequestId}&logisticsBillRequestId=${logisticsBillRequestId}`
    );
  },

  listAvailableLogisticsDeptFees(companyId: number, forwarderId?: number, currency?: string) {
    return client.get<LogisticsBillRequestDeptDto[]>("paymentRequest.listAvailableLogisticsDeptFees", {
      companyId,
      forwarderId,
      currency,
    });
  },

  addLogisticsDeptFee(paymentRequestId: number, deptFeeId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addLogisticsDeptFee?paymentRequestId=${paymentRequestId}&deptFeeId=${deptFeeId}`
    );
  },

  removeLogisticsDeptFee(paymentRequestId: number, deptFeeId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeLogisticsDeptFee?paymentRequestId=${paymentRequestId}&deptFeeId=${deptFeeId}`
    );
  },

  listAvailableDeliveryBookingSettlements(paymentRequestId: number) {
    return client.get<DeliveryBookingSettlementDto[]>("paymentRequest.listAvailableDeliveryBookingSettlements", {
      paymentRequestId,
    });
  },

  addDeliveryBookingSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addDeliveryBookingSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },

  removeDeliveryBookingSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeDeliveryBookingSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },

  listAvailableOtherFees(paymentRequestId: number) {
    return client.get<OtherFeeSimpleDto[]>("paymentRequest.listAvailableOtherFees", { paymentRequestId });
  },

  addOtherFee(paymentRequestId: number, otherFeeId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addOtherFee?paymentRequestId=${paymentRequestId}&otherFeeId=${otherFeeId}`
    );
  },

  removeOtherFee(paymentRequestId: number, otherFeeId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeOtherFee?paymentRequestId=${paymentRequestId}&otherFeeId=${otherFeeId}`
    );
  },
};

export default paymentRequestApi;