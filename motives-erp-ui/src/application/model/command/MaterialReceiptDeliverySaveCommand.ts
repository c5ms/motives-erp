export interface MaterialReceiptDeliverySaveCommand {
  receiptId?: number;
  deliveryInfos?: Array<DeliveryInfo>;
}

export interface DeliveryInfo {
  factoryId?: number;
  deliveryAddress?: string;
  deliveryContact?: string;
  deliveryPhone?: string;
}
