export interface CustomsAcceptanceQuery {
  customerId?: number;
  invoiceNo?: string;
  goodType?: string;
  customsType?: string;
  status?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  createAtRange?: [string, string];
  createAtStart?: string;
  createAtEnd?: string;
}
