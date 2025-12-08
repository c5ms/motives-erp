import type {PurchaseOrderDto} from "@/application/model/dto/PurchaseOrderDto.ts";
import PurchaseOrderStatus from "@/application/model/enums/PurchaseOrderStatus.ts";

export default {
  canEdit(purchaseOrder: PurchaseOrderDto) {
    return true;
  },
  canDelete(purchaseOrder: PurchaseOrderDto) {
    return !!purchaseOrder.id && purchaseOrder.status === PurchaseOrderStatus.DRAFT.name;
  },
  canSubmit(purchaseOrder: PurchaseOrderDto) {
    return !!purchaseOrder?.id && purchaseOrder?.status === PurchaseOrderStatus.DRAFT.name;
  },
};
