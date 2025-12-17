import type {ProductionOrderDto} from "@/application/model/dto/ProductionOrderDto";
import ProductionOrderStatus from "@/application/model/enums/ProductionOrderStatus.ts";

export default {

  canEdit(order: ProductionOrderDto) {
    return true;
  },

  canDelete(order: ProductionOrderDto) {
    return !!order.id && order.status === ProductionOrderStatus.DRAFT.name;
  },

  canSubmit(order: ProductionOrderDto) {
    return !!order?.id && order?.status === ProductionOrderStatus.DRAFT.name;
  },

  canRevoke(order: ProductionOrderDto) {
    return !!order?.id && order.status === ProductionOrderStatus.SUBMITTED.name;
  },
};
