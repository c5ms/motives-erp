import type { MaterialRegisterOrderDto } from "@/application/model/dto/MaterialRegisterOrderDto";
import MaterialRegisterOrderStatus from "@/application/model/enums/MaterialRegisterOrderStatus";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canDelete(order: MaterialRegisterOrderDto) {
  return allTrue([isExisting(order.id), isStatusEqual(order.status, MaterialRegisterOrderStatus.DRAFT.name)]);
}

function canEdit(order: MaterialRegisterOrderDto) {
  return allTrue([!order.id || isStatusEqual(order.status, MaterialRegisterOrderStatus.DRAFT.name)]);
}

function canSubmit(order: MaterialRegisterOrderDto) {
  return allTrue([
    isExisting(order.id),
    isStatusEqual(order.status, MaterialRegisterOrderStatus.DRAFT.name),
    (order.items?.length ?? 0) > 0,
  ]);
}

export default {
  canDelete,
  canEdit,
  canSubmit,
};
