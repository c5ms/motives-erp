export interface TaxRateMaintainCommand {
  country?: string;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
  rates?: Array<TaxRateItem>;
}

export interface TaxRateItem {
  taxType?: string;
  rate?: number;
}
