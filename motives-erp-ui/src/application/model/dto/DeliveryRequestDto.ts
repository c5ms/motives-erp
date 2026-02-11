import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type DeliveryBookingVo from "@/application/model/vo/DeliveryBookingVo.ts";

export default interface DeliveryRequestDto {
  id?: number;
  version?: number;
  deliveryType?: string;
  customerId?: number;
  customerVo?: CustomerVo;
  shipDate?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  no?: string;
  shipper?: string;
  consignee?: string;
  notifier?: string;
  loadingContact?: string;
  totalQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalCarton?: number;
  totalVolume?: number;
  totalValue?: number;
  transportType?: string;
  containerType?: string;
  containerQuantity?: number;
  packingDescription?: string;
  remark?: string;
  bulkShipmentId?: number;
  bulkShipmentNo?: string;
  invoiceNo?: string;
  invoiceNos?: string[];
  deliveryOrderId?: number;
  deliveryBookingVo?: DeliveryBookingVo;
  status?: string;
  createAt?: string;
  updateAt?: string;
}
