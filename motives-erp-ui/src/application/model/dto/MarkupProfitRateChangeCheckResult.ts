export interface MarkupProfitRateChangeCheckResult {
  needConfirm?: boolean;
  message?: string;
  oldProfitRate?: number;
  newProfitRate?: number;
  profitRateAffectedCount?: number;
  oldExchangeRate?: number;
  newExchangeRate?: number;
  exchangeRateAffectedCount?: number;
}
