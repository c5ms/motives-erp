import type { SampleOrderDto } from "@/application/model/dto/SampleOrderDto"
import SampleOrderStatus from "@/application/model/enums/SampleOrderStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(order: SampleOrderDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, SampleOrderStatus.DRAFT.name)]);
}

function canSubmit(order: SampleOrderDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, SampleOrderStatus.DRAFT.name)]);
}

function canEdit(order: SampleOrderDto) {
  return allTrue([isExisting(order?.id), isStatusEqual(order?.status, SampleOrderStatus.DRAFT.name)]);
}

function canComplete(order: SampleOrderDto) {
  return allTrue([
    isExisting(order?.id),
    !isStatusEqual(order?.status, SampleOrderStatus.DRAFT.name),
    !isStatusEqual(order?.status, SampleOrderStatus.COMPLETED.name),
    !isStatusEqual(order?.status, SampleOrderStatus.CANCELED.name),
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canComplete,
};
