import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import BulkOrderStatus from "@/application/model/enums/BulkOrderStatus.ts";

export default {

  canEdit(bulkOrder: BulkOrderDto) {
    return true;
  },

  canDelete(bulkOrder: BulkOrderDto) {
    return !!bulkOrder.id && bulkOrder.status === BulkOrderStatus.DRAFT.name;
  },

  canSubmit(bulkOrder: BulkOrderDto) {
    return !!bulkOrder?.id && bulkOrder?.status === BulkOrderStatus.DRAFT.name;
  },
};

