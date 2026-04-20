import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto';

export interface MonthlyExchangeRateMonthDto {
  year?: number;
  month?: number;
  rates?: CurrencyExchangeRateDto[];
}
