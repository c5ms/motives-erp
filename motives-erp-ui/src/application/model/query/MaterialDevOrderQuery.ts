export interface MaterialDevOrderQuery {
  customerId?: number;
  category?: string;
  status?: string;
  statusIn?: Array<string>;
  styleNo?: string;
}