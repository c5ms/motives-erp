import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";
import MaterialPurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";

export default {

  canEdit(order: MaterialPurchaseOrderDto) {
    return !!order?.id && order?.status === MaterialPurchaseOrderStatus.DRAFT.name;
  },

  canDelete(order: MaterialPurchaseOrderDto) {
    return !!order.id && order.status === MaterialPurchaseOrderStatus.DRAFT.name;
  },

  canSubmit(order: MaterialPurchaseOrderDto) {
    return !!order?.id && order?.status === MaterialPurchaseOrderStatus.DRAFT.name;
  },

  canRevoke(order: MaterialPurchaseOrderDto) {
    if (!order?.id || !order?.status) {
      return false;
    }
    if (order.status !== MaterialPurchaseOrderStatus.EFFECTIVE.name) {
      return false;
    }
    if (order.materialPurchaseContract && order.materialPurchaseContract.status === MaterialPurchaseContractStatus.EFFECTIVE.name) {
      return false;
    }
    return true;
  }
};

