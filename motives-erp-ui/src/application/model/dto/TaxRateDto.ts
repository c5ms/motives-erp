export interface TaxRateDto {
  taxType?: string;
  rate?: number;
}

export interface MonthlyTaxRateCountryDto {
  country?: string;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
  rates?: TaxRateDto[];
}

export interface MonthlyTaxRateSummaryDto {
  country?: string;
  effectiveDate?: string;
  expiryDate?: string;
  rateCount?: number;
  totalRate?: number;
  remark?: string;
}

export interface TaxRateMaintainCommand {
  country: string;
  effectiveDate: string;
  expiryDate: string;
  remark?: string;
  rates: {
    taxType: string;
    rate: number;
  }[];
}

export interface TaxRateMaintainResult {
  taxRate?: MonthlyTaxRateCountryDto;
  needConfirm?: boolean;
  message?: string;
  draftRecalculatedCount?: number;
  affectedEffectiveRequests?: string[];
}