import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type BulkShipmentItemDto from "@/application/model/dto/BulkShipmentItemDto.ts";

export default interface BulkShipmentDto {
  id?: number;
  version?: number;

  no?: string;

  customerId?: number;
  customer?: CustomerVo;

  invoiceNo?: string;

  productNames?: string[];
  styleNos?: string[];

  quantity?: number;
  grossWeight?: number;
  netWeight?: number;
  actualShipDate?: string;

  paymentMethod?: string;
  transportType?: string;
  incoterms?: string;

  totalAmount?: number;
  currency?: string;

  remark?: string;

  status?: string;
  deliveryStatus?: string;
  materialRemainStatus?: string;

  items?: BulkShipmentItemDto[];

  createAt?: string;
  updateAt?: string;
}
