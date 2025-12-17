import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";

export default {

  canEdit(order: MaterialPurchaseOrderDto) {
    return true;
  },

  canDelete(order: MaterialPurchaseOrderDto) {
    return !!order.id && order.status === MaterialPurchaseOrderStatus.DRAFT.name;
  },

  canSubmit(order: MaterialPurchaseOrderDto) {
    return !!order?.id && order?.status === MaterialPurchaseOrderStatus.DRAFT.name;
  }
};

