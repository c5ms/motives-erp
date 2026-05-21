import client from '@/framework/util/apiClient';
import type { LogisticsSettlementDto } from '@/application/model/dto/LogisticsSettlementDto';
import type { LogisticsSettlementQuery } from '@/application/model/query/LogisticsSettlementQuery';
import type { LogisticsSettlementFeeDto } from '@/application/model/dto/LogisticsSettlementFeeDto';
import type { PageQuery, PageResult } from '@/framework/util/Query';
import type { LogisticsFeeDto } from '@/application/model/dto/LogisticsFeeDto';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';

const logisticsSettlementApi = {
  query(params: LogisticsSettlementQuery, page: PageQuery) {
    return client.get<PageResult<LogisticsSettlementDto>>('logisticsSettlement.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<LogisticsSettlementDto>(`logisticsSettlement.getById?id=${id}`);
  },

  create(logisticsAcceptanceId: number, payerId: number, payeeId: number, currency: string) {
    return client.post<LogisticsSettlementDto>(`logisticsSettlement.create?logisticsAcceptanceId=${logisticsAcceptanceId}&payerId=${payerId}&payeeId=${payeeId}&currency=${currency}`);
  },

  save(dto: LogisticsSettlementDto) {
    return client.post<LogisticsSettlementDto>('logisticsSettlement.save', dto);
  },

  submit(id: number) {
    return client.post<LogisticsSettlementDto>(`logisticsSettlement.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<LogisticsSettlementDto>(`logisticsSettlement.revoke?id=${id}`);
  },

  delete(id: number) {
    return client.post(`logisticsSettlement.delete?id=${id}`);
  },

  availableFees(settlementId: number) {
    return client.get<LogisticsFeeDto[]>('logisticsSettlement.availableFees', { settlementId });
  },

  addFees(settlementId: number, feeIds: number[]) {
    return client.post<LogisticsSettlementDto>(`logisticsSettlement.addFees?settlementId=${settlementId}`, feeIds);
  },

  removeFee(settlementId: number, feeId: number) {
    return client.post<LogisticsSettlementDto>(`logisticsSettlement.removeFee?settlementId=${settlementId}&feeId=${feeId}`);
  },

  updateFee(settlementId: number, feeId: number, feeDto: LogisticsSettlementFeeDto) {
    return client.post<LogisticsSettlementDto>(`logisticsSettlement.updateFee?settlementId=${settlementId}&feeId=${feeId}`, feeDto);
  },

  addCustomFee(settlementId: number, command: { feeType: string; expectedAmount?: number; actualAmount?: number; remark?: string }) {
    return client.post<LogisticsSettlementDto>(`logisticsSettlement.addCustomFee?settlementId=${settlementId}`, command);
  },

  shipments(settlementId: number) {
    return client.get<BulkCostDto[]>(`logisticsSettlement.shipments?settlementId=${settlementId}`);
  },
};

export default logisticsSettlementApi;
