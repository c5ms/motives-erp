import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { TaxRateDto } from '@/application/model/dto/TaxRateDto';
import type { MonthlyTaxRateSummaryDto } from '@/application/model/dto/MonthlyTaxRateSummaryDto';
import type { MonthlyTaxRateCountryDto } from '@/application/model/dto/MonthlyTaxRateCountryDto';
import type { TaxRateMaintainCommand } from '@/application/model/command/TaxRateMaintainCommand';
import type { TaxRateMaintainResult } from '@/application/model/dto/TaxRateMaintainResult';

export type TaxRateSummaryQuery = {
  country?: string | null;
  effectiveDateFrom?: string | null;
  effectiveDateTo?: string | null;
};

const monthlyTaxRateApi = {
  listSummaries(params: TaxRateSummaryQuery, page: PageQuery) {
    return client.get<PageResult<MonthlyTaxRateSummaryDto>>('monthlyTaxRate.listSummaries', {
      ...params,
      ...page,
    });
  },

  getByCountryAndDateRange(country: string, effectiveDate: string, expiryDate: string) {
    return client.get<MonthlyTaxRateCountryDto>(`monthlyTaxRate.getByCountryAndDateRange?country=${country}&effectiveDate=${effectiveDate}&expiryDate=${expiryDate}`);
  },

  findByCountryAndDate(country: string, date: string) {
    return client.get<TaxRateDto[]>(`monthlyTaxRate.findByCountryAndDate?country=${country}&date=${date}`);
  },

  maintain(command: TaxRateMaintainCommand) {
    return client.post<TaxRateMaintainResult>('monthlyTaxRate.maintain', command);
  },

  deleteByCountryAndDateRange(country: string, effectiveDate: string, expiryDate: string) {
    return client.delete(`monthlyTaxRate.deleteByCountryAndDateRange?country=${country}&effectiveDate=${effectiveDate}&expiryDate=${expiryDate}`);
  },
};

export default monthlyTaxRateApi;