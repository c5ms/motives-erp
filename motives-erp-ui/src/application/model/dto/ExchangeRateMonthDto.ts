import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto.ts';

export interface ExchangeRateMonthDto {
  year?: number;
  month?: number;
  rates?: Array<CurrencyExchangeRateDto>;
}
