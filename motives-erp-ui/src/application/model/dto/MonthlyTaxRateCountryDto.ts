import type { TaxRateDto } from '@/application/model/dto/TaxRateDto.ts';

export interface MonthlyTaxRateCountryDto {
  country?: string;
  effectiveDate?: string;
  expiryDate?: string;
  remark?: string;
  rates?: Array<TaxRateDto>;
}
