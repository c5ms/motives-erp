import client from '@/framework/util/apiClient';
import type { DeliveryBookingSettlementDto } from '@/application/model/dto/DeliveryBookingSettlementDto';
import type { DeliveryBookingSettlementQuery } from '@/application/model/query/DeliveryBookingSettlementQuery';
import type { DeliveryBookingSettlementFeeDto } from '@/application/model/dto/DeliveryBookingSettlementFeeDto';
import type { PageQuery, PageResult } from '@/framework/util/Query';
import type { DeliveryBookingFeeDto } from '@/application/model/dto/DeliveryBookingFeeDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';

const deliveryBookingSettlementApi = {
  query(params: DeliveryBookingSettlementQuery, page: PageQuery) {
    return client.get<PageResult<DeliveryBookingSettlementDto>>('deliveryBookingSettlement.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.getById?id=${id}`);
  },

  create(deliveryBookingId: number, payerId: number, payeeId: number, currency: string) {
    return client.post<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.create?deliveryBookingId=${deliveryBookingId}&payerId=${payerId}&payeeId=${payeeId}&currency=${currency}`);
  },

  save(dto: DeliveryBookingSettlementDto) {
    return client.post<DeliveryBookingSettlementDto>('deliveryBookingSettlement.save', dto);
  },

  submit(id: number) {
    return client.post<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.revoke?id=${id}`);
  },

  delete(id: number) {
    return client.post(`deliveryBookingSettlement.delete?id=${id}`);
  },

  availableFees(settlementId: number) {
    return client.get<DeliveryBookingFeeDto[]>('deliveryBookingSettlement.availableFees', { settlementId });
  },

  addFees(settlementId: number, feeIds: number[]) {
    return client.post<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.addFees?settlementId=${settlementId}`, feeIds);
  },

  removeFee(settlementId: number, feeId: number) {
    return client.post<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.removeFee?settlementId=${settlementId}&feeId=${feeId}`);
  },

  updateFee(settlementId: number, feeId: number, feeDto: DeliveryBookingSettlementFeeDto) {
    return client.post<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.updateFee?settlementId=${settlementId}&feeId=${feeId}`, feeDto);
  },

  addCustomFee(settlementId: number, command: { feeType: string; expectedAmount?: number; actualAmount?: number; remark?: string }) {
    return client.post<DeliveryBookingSettlementDto>(`deliveryBookingSettlement.addCustomFee?settlementId=${settlementId}`, command);
  },

  shipments(settlementId: number) {
    return client.get<BulkShipmentDto[]>(`deliveryBookingSettlement.shipments?settlementId=${settlementId}`);
  },
};

export default deliveryBookingSettlementApi;
