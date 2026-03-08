export interface MaterialDevOrderQuery {
  customerId?: number;
  category?: string;
  status?: string;
  statusIn?: Array<string>;
  styleId?: number;
  season?: string;
}
