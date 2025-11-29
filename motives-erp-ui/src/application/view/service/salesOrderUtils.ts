import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import {SalesOrderStatus} from "@/application/common/enums.ts";

export default {

  canEdit(salesOrder: SalesOrderDto) {
    return true;
  },

  canDelete(salesOrder: SalesOrderDto) {
    return !!salesOrder.id && salesOrder.status === SalesOrderStatus.DRAFT;
  },

  canSubmit(salesOrder: SalesOrderDto) {
    return !!salesOrder?.id && salesOrder?.status === SalesOrderStatus.DRAFT;
  },
};

