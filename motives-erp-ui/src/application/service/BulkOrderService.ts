import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import BulkOrderStatus from "@/application/model/enums/BulkOrderStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(bulkOrder: BulkOrderDto) {
  return true;
}

function canDelete(bulkOrder: BulkOrderDto) {
  return allTrue([
    isExisting(bulkOrder.id),
    isStatusEqual(bulkOrder.status, BulkOrderStatus.DRAFT)
  ]);
}

function canSubmit(bulkOrder: BulkOrderDto) {
  return allTrue([
    isExisting(bulkOrder?.id),
    isStatusEqual(bulkOrder?.status, BulkOrderStatus.DRAFT)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
};
