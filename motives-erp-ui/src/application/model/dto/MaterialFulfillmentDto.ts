import type MaterialFulfillmentType from "@/application/model/enums/MaterialFulfillmentType.ts";

export default interface MaterialFulfillmentDto {
  id?: number;
  requirementId?: number;
  type?: keyof typeof MaterialFulfillmentType;
  purchaseOrderId?: number;
  purchaseItemId?: number;
  transferOrderId?: number;
  qty?: number;
}

