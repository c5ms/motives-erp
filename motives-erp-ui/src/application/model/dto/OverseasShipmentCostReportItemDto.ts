export interface OverseasShipmentCostReportItemDto {
  id?: number;
  shipmentId?: number;
  shipmentCostId?: number;
  costId?: number;
  costNo?: string;
  budgetId?: number;
  budgetNo?: string;
  costCreateBy?: number;
  costCreateByName?: string;
  costCreateByDeptName?: string;
  customerId?: number;
  customerShortName?: string;
  styleId?: number;
  bulkStyleNo?: string;
  invoiceNo?: string;
  orderPo?: string;
  shipDate?: string;
  emlHead?: string;
  factoryName?: string;
  shipQuantity?: number;
  settlementCompanyName?: string;
  exchangeRates?: string;
  companyCostDetails?: Array<CompanyCostDetail>;
  taxCostUsd?: number;
  commissionCost1Usd?: number;
  commissionCost2Usd?: number;
  otherCostUsd?: number;
  totalCostUsd?: number;
  foreignExchangeUsd?: number;
  profitUsd?: number;
  profitRate?: number;
}

export interface CompanyCostDetail {
  companyId?: number;
  companyShortName?: string;
  companyRegion?: string;
  fabricRawUsd?: number;
  fabricMarkupUsd?: number;
  accessoryRawUsd?: number;
  accessoryMarkupUsd?: number;
  processingRawUsd?: number;
  processingMarkupUsd?: number;
  bulkOriginPortFeeUsd?: number;
  bulkDestPortFeeUsd?: number;
  bulkFreightUsd?: number;
  materialLogisticsUsd?: number;
}