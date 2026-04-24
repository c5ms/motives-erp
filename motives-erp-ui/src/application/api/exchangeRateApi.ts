import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { BizDictDto } from '@/application/model/dto/BizDictDto';
import type { MonthlyExchangeRateMonthDto } from '@/application/model/dto/MonthlyExchangeRateMonthDto';
import type { MonthlyExchangeRateSummaryDto } from '@/application/model/dto/MonthlyExchangeRateSummaryDto';
import type { ExchangeRateMaintainCommand } from '@/application/model/command/ExchangeRateMaintainCommand';

export type ExchangeRateMonthSummaryQuery = {
  year?: number | null;
  month?: number | null;
};

const exchangeRateApi = {
  listMonthSummaries(params: ExchangeRateMonthSummaryQuery, page: PageQuery) {
    return client.get<PageResult<MonthlyExchangeRateSummaryDto>>('exchangeRate.listMonthSummaries', {
      ...params,
      ...page,
    });
  },

  getByYearMonth(year: number, month: number) {
    return client.get<MonthlyExchangeRateMonthDto>(`exchangeRate.getByYearMonth?year=${year}&month=${month}`);
  },

  maintain(command: ExchangeRateMaintainCommand) {
    return client.post<MonthlyExchangeRateMonthDto>('exchangeRate.maintain', command);
  },

  copyFromLastMonth(year: number, month: number) {
    return client.post<MonthlyExchangeRateMonthDto>(`exchangeRate.copyFromLastMonth?year=${year}&month=${month}`);
  },

  listEnabledCurrencies() {
    return client.get<BizDictDto[]>('exchangeRate.listEnabledCurrencies');
  },
};

export default exchangeRateApi;
