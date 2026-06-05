import client from '@/framework/util/apiClient.ts';
import type { PaymentRequestDto } from '@/application/model/dto/PaymentRequestDto';
import type { PaymentRequestQuery } from '@/application/model/query/PaymentRequestQuery';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';
import type { ProductionSettlementDto } from '@/application/model/dto/ProductionSettlementDto';
import type { LogisticsSettlementDto } from '@/application/model/dto/LogisticsSettlementDto';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import type { PaymentRequestContractAdvanceGroupDto } from '@/application/model/dto/PaymentRequestContractAdvanceGroupDto';
import type { LogisticsBillRequestDto } from '@/application/model/dto/LogisticsBillRequestDto';
import type { LogisticsBillRequestDeptDto } from '@/application/model/dto/LogisticsBillRequestDeptDto';
import type { OtherFeeSimpleDto } from '@/application/model/dto/OtherFeeSimpleDto';
import type { PurchaseSampleApplicationSimpleDto } from '@/application/model/dto/PurchaseSampleApplicationSimpleDto';
import type { TariffSettlementDto } from '@/application/model/dto/TariffSettlementDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const paymentRequestApi = {
  query(params: PaymentRequestQuery, page: PageQuery) {
    return client.get<PageResult<PaymentRequestDto>>('paymentRequest.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<PaymentRequestDto>('paymentRequest.getById', { id });
  },

create(biz: string, companyId: number, payeeId: number, currency: string, paymentMethod: string, payeeType?: string) {
    let url = `paymentRequest.create?biz=${biz}&companyId=${companyId}&payeeId=${payeeId}&currency=${currency}&paymentMethod=${paymentMethod}`;
    if (payeeType) {
      url += `&payeeType=${payeeType}`;
    }
    return client.post<PaymentRequestDto>(url);
  },

  createAdvancePayment(biz: string, contractId: number, amount: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.createAdvancePayment?biz=${biz}&contractId=${contractId}&amount=${amount}`);
  },

  listAvailableContractsForPurchaseAdvance() {
    return client.get<PurchaseOrderDto[]>('paymentRequest.listAvailableContractsForPurchaseAdvance');
  },

  listAvailableContractsForProductionAdvance() {
    return client.get<ProductionContractDto[]>('paymentRequest.listAvailableContractsForProductionAdvance');
  },

  save(dto: PaymentRequestDto) {
    return client.post<PaymentRequestDto>('paymentRequest.save', dto);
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
    return client.get<PurchaseSettlementDto[]>('paymentRequest.listAvailableMaterialSettlements', {
      paymentRequestId,
    });
  },

  listAvailableProductionSettlements(paymentRequestId: number) {
    return client.get<ProductionSettlementDto[]>('paymentRequest.listAvailableProductionSettlements', {
      paymentRequestId,
    });
  },

  addMaterialSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.addMaterialSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`);
  },

  addMaterialSettlements(paymentRequestId: number, settlementIds: number[]) {
    return client.post<PaymentRequestDto>(`paymentRequest.addMaterialSettlements?paymentRequestId=${paymentRequestId}`, settlementIds);
  },

  addProductionSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.addProductionSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`);
  },

  addProductionSettlements(paymentRequestId: number, settlementIds: number[]) {
    return client.post<PaymentRequestDto>(`paymentRequest.addProductionSettlements?paymentRequestId=${paymentRequestId}`, settlementIds);
  },

  removeMaterialSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.removeMaterialSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`);
  },

  removeProductionSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.removeProductionSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`);
  },

  listContractAdvanceGroups(paymentRequestId: number) {
    return client.get<PaymentRequestContractAdvanceGroupDto[]>('paymentRequest.listContractAdvanceGroups', {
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
    return client.get<LogisticsBillRequestDto[]>('paymentRequest.listAvailableLogisticsBillRequests');
  },

  listBoundLogisticsBillRequests(paymentRequestId: number) {
    return client.get<LogisticsBillRequestDto[]>('paymentRequest.listBoundLogisticsBillRequests', { paymentRequestId });
  },

  addLogisticsBillRequest(paymentRequestId: number, logisticsBillRequestId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.addLogisticsBillRequest?paymentRequestId=${paymentRequestId}&logisticsBillRequestId=${logisticsBillRequestId}`);
  },

  removeLogisticsBillRequest(paymentRequestId: number, logisticsBillRequestId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.removeLogisticsBillRequest?paymentRequestId=${paymentRequestId}&logisticsBillRequestId=${logisticsBillRequestId}`);
  },

  listAvailableLogisticsDeptFees(companyId: number, forwarderId?: number, currency?: string) {
    return client.get<LogisticsBillRequestDeptDto[]>('paymentRequest.listAvailableLogisticsDeptFees', {
      companyId,
      forwarderId,
      currency,
    });
  },

  addLogisticsDeptFee(paymentRequestId: number, deptFeeId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.addLogisticsDeptFee?paymentRequestId=${paymentRequestId}&deptFeeId=${deptFeeId}`);
  },

  removeLogisticsDeptFee(paymentRequestId: number, deptFeeId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.removeLogisticsDeptFee?paymentRequestId=${paymentRequestId}&deptFeeId=${deptFeeId}`);
  },

  listAvailableLogisticsSettlements(paymentRequestId: number) {
    return client.get<LogisticsSettlementDto[]>('paymentRequest.listAvailableLogisticsSettlements', {
      paymentRequestId,
    });
  },

  addLogisticsSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.addLogisticsSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`);
  },

  addLogisticsSettlements(paymentRequestId: number, settlementIds: number[]) {
    return client.post<PaymentRequestDto>(`paymentRequest.addLogisticsSettlements?paymentRequestId=${paymentRequestId}`, settlementIds);
  },

  removeLogisticsSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(`paymentRequest.removeLogisticsSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`);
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

  listAvailableSampleApplications(paymentRequestId: number) {
    return client.get<PurchaseSampleApplicationSimpleDto[]>("paymentRequest.listAvailableSampleApplications", { paymentRequestId });
  },

  addSampleApplication(paymentRequestId: number, applicationId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addSampleApplication?paymentRequestId=${paymentRequestId}&applicationId=${applicationId}`
    );
  },

  removeSampleApplication(paymentRequestId: number, applicationId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeSampleApplication?paymentRequestId=${paymentRequestId}&applicationId=${applicationId}`
    );
  },

  listAvailableTariffSettlements(paymentRequestId: number) {
    return client.get<TariffSettlementDto[]>("paymentRequest.listAvailableTariffSettlements", { paymentRequestId });
  },

  addTariffSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.addTariffSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },

  removeTariffSettlement(paymentRequestId: number, settlementId: number) {
    return client.post<PaymentRequestDto>(
      `paymentRequest.removeTariffSettlement?paymentRequestId=${paymentRequestId}&settlementId=${settlementId}`
    );
  },
};

export default paymentRequestApi;
