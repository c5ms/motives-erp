export interface MaterialSampleOrderQuery {
  customerId?: number;
  category?: string;
  status?: string;
  statusIn?: Array<string>;
  styleId?: number;
  applyCategory?: string;
}
