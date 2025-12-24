export default interface MaterialPlanItemVo {
  id?: number;
  demandQty?: number;
  acquiredQty?: number;
  pendingQty?: number;
  materialColor?: string;
  materialSize?: string;
  materialConsumption?: number;
  materialLossRate?: number;
  materialCategory?: string;
}
