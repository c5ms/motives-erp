import type {ProductionOrderDto} from "@/application/model/dto/ProductionOrderDto";
import ProductionOrderStatus from "@/application/model/enums/ProductionOrderStatus.ts";

export default {

  canEdit(order: ProductionOrderDto) {
    return !!order?.id && order.status === ProductionOrderStatus.DRAFT.name;
  },

  canDelete(order: ProductionOrderDto) {
    return !!order.id && order.status === ProductionOrderStatus.DRAFT.name;
  },

  canSubmit(order: ProductionOrderDto) {
    return !!order?.id && order?.status === ProductionOrderStatus.DRAFT.name;
  },

  canRevoke(order: ProductionOrderDto) {
    if (!order?.id || order.status !== ProductionOrderStatus.EFFECTIVE.name) {
      return false;
    }
    if (order.contract?.status === 'EFFECTIVE') {
      return false;
    }
    return true;
  },
};
