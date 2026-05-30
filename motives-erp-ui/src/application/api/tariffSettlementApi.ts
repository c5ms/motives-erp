import client from '@/framework/util/apiClient';
import type { TariffSettlementDto } from '@/application/model/dto/TariffSettlementDto';
import type { TariffSettlementQuery } from '@/application/model/query/TariffSettlementQuery';
import type { TariffSettlementFeeDto } from '@/application/model/dto/TariffSettlementFeeDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { PageQuery, PageResult } from '@/framework/util/Query';

const tariffSettlementApi = {
  query(params: TariffSettlementQuery, page: PageQuery) {
    return client.get<PageResult<TariffSettlementDto>>('tariffSettlement.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<TariffSettlementDto>(`tariffSettlement.getById?id=${id}`);
  },

  create(customerId: number, currency: string, companyId: number, payeeId: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.create?customerId=${customerId}&currency=${currency}&companyId=${companyId}&payeeId=${payeeId}`);
  },

  save(dto: TariffSettlementDto) {
    return client.post<TariffSettlementDto>(`tariffSettlement.save?id=${dto.id}`, dto);
  },

  delete(id: number) {
    return client.post(`tariffSettlement.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.revoke?id=${id}`);
  },

  listAvailableShipments(settlementId: number, shipDateStart?: string, shipDateEnd?: string) {
    return client.get<BulkShipmentDto[]>(`tariffSettlement.listAvailableShipments?id=${settlementId}`, { shipDateStart, shipDateEnd });
  },

  listBoundShipments(settlementId: number) {
    return client.get<BulkShipmentDto[]>(`tariffSettlement.listBoundShipments?id=${settlementId}`);
  },

  addShipment(settlementId: number, shipmentId: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.addShipment?id=${settlementId}&shipmentId=${shipmentId}`);
  },

  removeShipment(settlementId: number, shipmentId: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.removeShipment?id=${settlementId}&shipmentId=${shipmentId}`);
  },

  updateShipmentAmount(settlementId: number, shipmentId: number, amount: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.updateShipmentAmount?id=${settlementId}&shipmentId=${shipmentId}&amount=${amount}`);
  },

  listFees(settlementId: number) {
    return client.get<TariffSettlementFeeDto[]>(`tariffSettlement.listFees?id=${settlementId}`);
  },

  updateFees(settlementId: number, fees: TariffSettlementFeeDto[]) {
    return client.post<TariffSettlementDto>(`tariffSettlement.updateFees?id=${settlementId}`, fees);
  },

  updateShipmentFees(settlementId: number, shipmentId: number, fees: TariffSettlementFeeDto[]) {
    return client.post<TariffSettlementDto>(`tariffSettlement.updateShipmentFees?id=${settlementId}&shipmentId=${shipmentId}`, fees);
  },

  batchUpdateShipmentAmounts(settlementId: number, items: { shipmentId: number; amount: number }[]) {
    return client.post<TariffSettlementDto>(`tariffSettlement.batchUpdateShipmentAmounts?id=${settlementId}`, { items });
  },

  batchRemoveShipments(settlementId: number, shipmentIds: number[]) {
    return client.post<TariffSettlementDto>(`tariffSettlement.batchRemoveShipments?id=${settlementId}`, shipmentIds);
  },

  attachPayment(settlementId: number, paymentRequestId: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.attachPayment?id=${settlementId}&paymentRequestId=${paymentRequestId}`);
  },

  detachPayment(settlementId: number, paymentRequestId: number) {
    return client.post<TariffSettlementDto>(`tariffSettlement.detachPayment?id=${settlementId}&paymentRequestId=${paymentRequestId}`);
  },
};

export default tariffSettlementApi;