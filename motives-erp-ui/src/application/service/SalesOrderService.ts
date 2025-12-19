import type SalesOrderDto from "@/application/model/dto/SalesOrderDto.ts";
import SalesOrderStatus from "@/application/model/enums/SalesOrderStatus.ts";
import SalesOrderScheduleStatus from "@/application/model/enums/SalesOrderScheduleStatus.ts";

export default {

  canEdit(salesOrder: SalesOrderDto) {
    return true;
  },

  canDelete(salesOrder: SalesOrderDto) {
    return !!salesOrder.id && salesOrder.status === SalesOrderStatus.DRAFT.name;
  },

  canSubmit(salesOrder: SalesOrderDto) {
    return !!salesOrder?.id && salesOrder?.status === SalesOrderStatus.DRAFT.name;
  },

  canApplyProductionSchedule(salesOrder: SalesOrderDto) {
    return !!salesOrder?.id && salesOrder?.status === SalesOrderStatus.EFFECTIVE.name && salesOrder?.scheduleStatus === SalesOrderScheduleStatus.PENDING.name;
  },
};

