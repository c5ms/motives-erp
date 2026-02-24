export interface MaterialSampleOrderQuery {
  customerId?: number;
  category?: string;
  status?: string;
  statusIn?: Array<string>;
}