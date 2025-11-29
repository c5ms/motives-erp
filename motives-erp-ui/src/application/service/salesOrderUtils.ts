import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canEdit(salesOrder: SalesOrderDto) {
    return true;
  },

  canDelete(salesOrder: SalesOrderDto) {
    return !!salesOrder.id && salesOrder.status === SysEnums.SalesOrderStatus.DRAFT;
  },

  canSubmit(salesOrder: SalesOrderDto) {
    return !!salesOrder?.id && salesOrder?.status === SysEnums.SalesOrderStatus.DRAFT;
  },
};

