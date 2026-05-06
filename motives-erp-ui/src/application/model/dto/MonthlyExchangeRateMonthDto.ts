import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto.ts';

export interface MonthlyExchangeRateMonthDto {
  year?: number;
  month?: number;
  rates?: Array<CurrencyExchangeRateDto>;
}
