import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto.ts";

import {SalesOrderStatus} from "@/application/model/enum/SalesOrderStatus.ts";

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

