export interface TaxRateDto {
  id?: number;
  country?: string;
  taxCategory?: string;
  taxType?: string;
  rate?: number;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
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
    id?: number;
    taxCategory: string;
    taxType: string;
    rate: number;
  }[];
}