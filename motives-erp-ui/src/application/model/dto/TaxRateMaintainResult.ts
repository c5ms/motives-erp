import type { MonthlyTaxRateCountryDto } from '@/application/model/dto/MonthlyTaxRateCountryDto.ts';

export interface TaxRateMaintainResult {
  taxRate?: Partial<MonthlyTaxRateCountryDto>;
  needConfirm?: boolean;
  message?: string;
  draftRecalculatedCount?: number;
  affectedEffectiveRequests?: Array<string>;
}
