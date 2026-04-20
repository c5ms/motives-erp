export interface ExchangeRateMaintainCommand {
  year: number;
  month: number;
  rates: { currency: string; rate: number }[];
}
