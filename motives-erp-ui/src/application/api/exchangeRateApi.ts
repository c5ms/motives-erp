import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { BizDictDto } from '@/application/model/dto/BizDictDto';
import type { ExchangeRateMonthDto } from '@/application/model/dto/ExchangeRateMonthDto';
import type { ExchangeRateSummaryDto } from '@/application/model/dto/ExchangeRateSummaryDto';
import type { ExchangeRateMaintainCommand } from '@/application/model/command/ExchangeRateMaintainCommand';

export type ExchangeRateMonthSummaryQuery = {
  year?: number | null;
  month?: number | null;
};

const exchangeRateApi = {
  listMonthSummaries(params: ExchangeRateMonthSummaryQuery, page: PageQuery) {
    return client.get<PageResult<ExchangeRateSummaryDto>>('exchangeRate.listMonthSummaries', {
      ...params,
      ...page,
    });
  },

  getByYearMonth(year: number, month: number) {
    return client.get<ExchangeRateMonthDto>(`exchangeRate.getByYearMonth?year=${year}&month=${month}`);
  },

  maintain(command: ExchangeRateMaintainCommand) {
    return client.post<ExchangeRateMonthDto>('exchangeRate.maintain', command);
  },

  copyFromLastMonth(year: number, month: number) {
    return client.post<ExchangeRateMonthDto>(`exchangeRate.copyFromLastMonth?year=${year}&month=${month}`);
  },

  listEnabledCurrencies() {
    return client.get<BizDictDto[]>('exchangeRate.listEnabledCurrencies');
  },
};

export default exchangeRateApi;