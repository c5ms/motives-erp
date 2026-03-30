export interface CurrencyExchangeRateDto {
  id?: number
  currency?: string
  rate?: number
  materialCostLocal?: number
  processingCostLocal?: number
  materialCostUsd?: number
  processingCostUsd?: number
  totalCostLocal?: number
  totalCostUsd?: number
}