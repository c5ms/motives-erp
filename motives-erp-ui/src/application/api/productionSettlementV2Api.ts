import client from "@/framework/util/apiClient.ts";
import type { ProductionSettlementV2Dto } from "@/application/model/dto/ProductionSettlementV2Dto.ts";
import type { ProductionSettlementFeeDto } from "@/application/model/dto/ProductionSettlementFeeDto.ts";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto.ts";
import type { ProductionSettlementV2Query } from "@/application/model/query/ProductionSettlementV2Query.ts";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const productionSettlementV2Api = {
  query(params: ProductionSettlementV2Query, page: PageQuery) {
    return client.get<PageResult<ProductionSettlementV2Dto>>("productionSettlementV2.query", { ...params, ...page });
  },

  getById(id: number) {
    return client.get<ProductionSettlementV2Dto>("productionSettlementV2.getById", { id });
  },

  create(contractId: number) {
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.create?contractId=${contractId}`);
  },

  save(dto: ProductionSettlementV2Dto) {
    return client.post<ProductionSettlementV2Dto>("productionSettlementV2.save", dto);
  },

  delete(id: number) {
    return client.post<void>(`productionSettlementV2.delete?id=${id}`);
  },

  listAvailableShipments(settlementId: number) {
    return client.get<BulkShipmentDto[]>("productionSettlementV2.listAvailableShipments", { settlementId });
  },

  listBoundShipments(settlementId: number) {
    return client.get<BulkShipmentDto[]>("productionSettlementV2.listBoundShipments", { settlementId });
  },

  addShipment(settlementId: number, shipmentId: number) {
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.addShipment?settlementId=${settlementId}&shipmentId=${shipmentId}`);
  },

  removeShipment(settlementId: number, shipmentId: number) {
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.removeShipment?settlementId=${settlementId}&shipmentId=${shipmentId}`);
  },

  updateSettlementInfo(settlementId: number, shipmentId: number, settledUnitPrice: number, settlementRemark?: string) {
    const params = `settlementId=${settlementId}&shipmentId=${shipmentId}&settledUnitPrice=${settledUnitPrice}`;
    const remarkParam = settlementRemark ? `&settlementRemark=${encodeURIComponent(settlementRemark)}` : '';
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.updateSettlementInfo?${params}${remarkParam}`);
  },

  updateShipmentFees(settlementId: number, shipmentId: number, fees: ProductionSettlementFeeDto[]) {
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.updateShipmentFees?settlementId=${settlementId}&shipmentId=${shipmentId}`, fees);
  },

  selectContractFees(id: number, contractFeeIds: number[]) {
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.selectContractFees?id=${id}`, contractFeeIds);
  },

  submit(id: number) {
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.submit?id=${id}`);
  },

  revoke(id: number) {
    return client.post<ProductionSettlementV2Dto>(`productionSettlementV2.revoke?id=${id}`);
  },
};

export default productionSettlementV2Api;