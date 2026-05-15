import client from '@/framework/util/apiClient.ts';
import type { ProductionSettlementDto } from '@/application/model/dto/ProductionSettlementDto.ts';
import type { ProductionSettlementFeeDto } from '@/application/model/dto/ProductionSettlementFeeDto.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto';
import type { ProductionSettlementQuery } from '@/application/model/query/ProductionSettlementQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const productionSettlementApi = {
  query(params: ProductionSettlementQuery, page: PageQuery) {
    return client.get<PageResult<ProductionSettlementDto>>('productionSettlement.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<ProductionSettlementDto>('productionSettlement.getById', { id });
  },

  create(contractId: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.create?contractId=${contractId}`);
  },

  save(dto: ProductionSettlementDto) {
    return client.post<ProductionSettlementDto>('productionSettlement.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`productionSettlement.delete?id=${id}`);
  },

  listAvailableShipments(settlementId: number) {
    return client.get<BulkShipmentDto[]>('productionSettlement.listAvailableShipments', { settlementId });
  },

  listBoundShipments(settlementId: number) {
    return client.get<BulkShipmentDto[]>('productionSettlement.listBoundShipments', { settlementId });
  },

  addShipment(settlementId: number, shipmentId: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.addShipment?settlementId=${settlementId}&shipmentId=${shipmentId}`);
  },

  removeShipment(settlementId: number, shipmentId: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.removeShipment?settlementId=${settlementId}&shipmentId=${shipmentId}`);
  },

  updateSettlementInfo(settlementId: number, shipmentId: number, settledUnitPrice: number, settlementRemark?: string) {
    const params = `settlementId=${settlementId}&shipmentId=${shipmentId}&settledUnitPrice=${settledUnitPrice}`;
    const remarkParam = settlementRemark ? `&settlementRemark=${encodeURIComponent(settlementRemark)}` : '';
    return client.post<ProductionSettlementDto>(`productionSettlement.updateSettlementInfo?${params}${remarkParam}`);
  },

  updateShipmentFees(settlementId: number, shipmentId: number, fees: ProductionSettlementFeeDto[]) {
    return client.post<ProductionSettlementDto>(`productionSettlement.updateShipmentFees?settlementId=${settlementId}&shipmentId=${shipmentId}`, fees);
  },

  selectContractFees(id: number, contractFeeIds: number[]) {
    return client.post<ProductionSettlementDto>(`productionSettlement.selectContractFees?id=${id}`, contractFeeIds);
  },

  submit(id: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.revoke?id=${id}`);
  },

  listAvailableOtherFees(id: number) {
    return client.get<OtherFeeDto[]>('productionSettlement.listAvailableOtherFees', { settlementId: id });
  },

  includeOtherFee(id: number, otherFeeId: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.includeOtherFee?settlementId=${id}&otherFeeId=${otherFeeId}`);
  },

  removeOtherFee(id: number, otherFeeId: number) {
    return client.post<ProductionSettlementDto>(`productionSettlement.removeOtherFee?settlementId=${id}&otherFeeId=${otherFeeId}`);
  },

  allocateOtherFee(settlementId: number, otherFeeId: number, allocations: Array<{ shipmentId: number; amount: number; remark?: string }>) {
    return client.post<ProductionSettlementDto>(`productionSettlement.allocateOtherFee?settlementId=${settlementId}&otherFeeId=${otherFeeId}`, allocations);
  },
};

export default productionSettlementApi;
