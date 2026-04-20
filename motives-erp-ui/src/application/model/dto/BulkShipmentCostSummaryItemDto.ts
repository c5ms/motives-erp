import type { BulkShipmentCostSummaryCompanyCostDto } from './BulkShipmentCostSummaryCompanyCostDto';

export interface BulkShipmentCostSummaryItemDto {
  id?: number;
  costId?: number;
  costNo?: string;
  customerId?: number;
  customerShortName?: string;
  styleId?: number;
  styleNo?: string;
  shipmentId?: number;
  invoiceNo?: string;
  orderPo?: string;
  shipDate?: string;
  emlHead?: string;
  factoryName?: string;
  shipQuantity?: number;
  exchangeRate?: number;
  companyName?: string;
  fabricCostUsd?: number;
  /** 面料含税原币 */
  fabricCostOriginal?: number;
  /** 面料不含税原币 */
  fabricCostOriginalWithoutTax?: number;
  /** 面料币种 */
  fabricCostCurrency?: string;
  accessoryCostUsd?: number;
  /** 辅料含税原币 */
  accessoryCostOriginal?: number;
  /** 辅料不含税原币 */
  accessoryCostOriginalWithoutTax?: number;
  /** 辅料币种 */
  accessoryCostCurrency?: string;
  fabricCostRmb?: number;
  accessoryCostRmb?: number;
  processingCostRmb?: number;
  processingCostUsd?: number;
  /** 加工含税原币 */
  processingCostOriginal?: number;
  /** 加工不含税原币 */
  processingCostOriginalWithoutTax?: number;
  /** 加工币种 */
  processingCostCurrency?: string;
  processingCostWithTaxRmb?: number;
  totalUsdCost?: number;
  commissionCost1Usd?: number;
  commissionCost2Usd?: number;
  totalRmbCost?: number;
  shippingCostUsd?: number;
  domesticFreightRmb?: number;
  foreignFreightUsd?: number;
  originPortFeeRmb?: number;
  originPortFeeUsd?: number;
  destPortFeeRmb?: number;
  destPortFeeUsd?: number;
  taxCostUsd?: number;
  otherCostUsd?: number;
  /** 面辅料出口运费分摊USD */
  fabricAccessoryExportFreightUsd?: number;
  foreignExchangeAmountUsd?: number;
  profitUsd?: number;
  profitRate?: number;
  companyCosts?: BulkShipmentCostSummaryCompanyCostDto[];
}
