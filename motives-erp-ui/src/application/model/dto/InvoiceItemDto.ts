export interface InvoiceItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  name?: string;
  size?: string;
  unit?: string;
  number?: number;
  price?: number;
  priceText?: string;
  amount?: number;
  rate?: number;
  tax?: number;
  surplusQty?: number;
  surplusAmount?: number;
}
