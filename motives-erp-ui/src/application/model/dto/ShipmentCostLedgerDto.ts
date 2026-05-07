export interface ShipmentCostLedgerDto {
  id?: number;
  shipmentId?: number;
  ownerCompanyId?: number;
  ownerFactoryId?: number;
  ownerType?: string;
  ownerName?: string;
  ownerRegion?: string;
  counterpartyCompanyId?: number;
  counterpartySupplierId?: number;
  counterpartyFactoryId?: number;
  counterpartyType?: string;
  counterpartyName?: string;
  costType?: string;
  feeType?: string;
  goodType?: string;
  currency?: string;
  amount?: number;
  amountUsd?: number;
  amountRmbWithoutTax?: number;
  amountRmbWithTax?: number;
  costDate?: string;
}
