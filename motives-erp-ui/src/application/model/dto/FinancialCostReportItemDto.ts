import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto.ts';
import type { ShipmentCostLedgerDto } from '@/application/model/dto/ShipmentCostLedgerDto.ts';

export interface FinancialCostReportItemDto {
  id?: number;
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
  shipmentId?: number;
  invoiceNo?: string;
  orderPo?: string;
  shipDate?: string;
  emlHead?: string;
  factoryName?: string;
  shipQuantity?: number;
  settlementCompanyName?: string;
  materialCostUsd?: number;
  processingCostUsd?: number;
  shippingCostUsd?: number;
  totalCostUsd?: number;
  fabricCostUsd?: number;
  accessoryCostUsd?: number;
  domesticCostUsd?: number;
  fabricCostRmb?: number;
  accessoryCostRmb?: number;
  processingCostRmbWithoutTax?: number;
  processingCostRmbWithTax?: number;
  portFeeRmb?: number;
  transportFeeRmb?: number;
  domesticCostRmb?: number;
  commissionCost1Usd?: number;
  commissionCost2Usd?: number;
  taxCostUsd?: number;
  otherCostUsd?: number;
  foreignExchangeAmountUsd?: number;
  profitUsd?: number;
  profitRate?: number;
  exchangeRates?: Array<CurrencyExchangeRateDto>;
  costLedgers?: Array<ShipmentCostLedgerDto>;
  companyShippingCosts?: Array<CompanyShippingCost>;
}

export interface CompanyShippingCost {
  companyId?: number;
  feeTypeCate?: string;
  goodType?: string;
  amountUsd?: number;
}
