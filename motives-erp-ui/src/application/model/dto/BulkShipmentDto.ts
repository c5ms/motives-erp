import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type BulkShipmentItemDto from "@/application/model/dto/BulkShipmentItemDto.ts";

export default interface BulkShipmentDto {
  id?: number;
  version?: number;

  no?: string; // 后端为 No 对象，这里用字符串展示即可

  type?: string;

  customerId?: number;
  customer?: CustomerVo;

  invoiceNo?: string;

  // 分类与品名
  category?: string;
  productNameCn?: string;
  productNameEn?: string;

  // 收发货与通知
  shipper?: string;
  shipperType?: string;
  consignee?: string;
  consigneeType?: string;
  notifier?: string;
  notifierType?: string;

  // 港口与数量
  originPort?: string;
  destinationPort?: string;
  quantity?: number;
  grossWeight?: number;
  arrivalDate?: string;
  departureDate?: string;
  totalBoxes?: number;
  volume?: number;

  // 运输与条款
  paymentMethod?: string;
  transportType?: string;
  incoterms?: string;
  isSplitDeclaration?: boolean;
  isCombinedBill?: boolean;

  // 装箱信息
  packingDate?: string;
  packingType?: string;
  packingQuantity?: number;
  packingMethod?: string;
  packingPacking?: string;

  // 联系与费用
  loadingContact?: string;
  loadingPhone?: string;
  costBearer?: string;
  totalAmount?: number;
  currency?: string;

  remark?: string;

  status?: string;

  items?: BulkShipmentItemDto[];

  createAt?: string;
  updateAt?: string;
}

