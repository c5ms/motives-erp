import type {SalesOrder} from "@/application/api/salesOrderApi.ts";
import {SalesOrderStatus} from "@/application/common/enums.ts";

export default {

  canEdit(salesOrder: SalesOrder) {
    return true;
  },

  canDelete(salesOrder: SalesOrder) {
    return !!salesOrder.id && salesOrder.status === SalesOrderStatus.DRAFT;
  },

  canSubmit(salesOrder: SalesOrder) {
    return !!salesOrder?.id && salesOrder?.status === SalesOrderStatus.DRAFT;
  },
};

