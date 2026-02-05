import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type ShipmentOrderItemDto from "@/application/model/dto/ShipmentOrderItemDto.ts";

export interface PartnerInfoDto {
  type?: string;
  id?: number;
  name?: string;
  phone?: string;
  address?: string;
}

export default interface ShipmentOrderDto {
  id?: number;
  version?: number;
  no?: string;
  customerId?: number;
  customer?: CustomerVo;
  invoiceNos?: string[];
  category?: string;
  productNameCn?: string;
  productNameEn?: string;
  shipper?: PartnerInfoDto;
  consignee?: PartnerInfoDto;
  notifier?: PartnerInfoDto;
  originPort?: string;
  destinationPort?: string;
  quantity?: number;
  grossWeight?: number;
  arrivalDate?: string;
  departureDate?: string;
  boxes?: number;
  volume?: number;
  paymentMethod?: string;
  transportType?: string;
  incoterms?: string;
  isSplitDeclaration?: boolean;
  isCombinedBill?: boolean;
  packingDate?: string;
  packingType?: string;
  packingQuantity?: number;
  packingMethod?: string;
  packingPacking?: string;
  loadingContact?: string;
  loadingPhone?: string;
  costBearer?: string;
  totalAmount?: number;
  currency?: string;
  remark?: string;
  status?: string;
  items?: ShipmentOrderItemDto[];
  createAt?: string;
  updateAt?: string;
}
