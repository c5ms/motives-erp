export interface ExchangeRateMaintainCommand {
  year?: number;
  month?: number;
  rates?: Array<CurrencyRateItem>;
}

export interface CurrencyRateItem {
  currency?: string;
  rate?: number;
}
