import type { MaterialPurchaseOrderDto } from "@/application/model/dto/MaterialPurchaseOrderDto"
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(order: MaterialPurchaseOrderDto) {
  return isStatusEqual(order?.status, MaterialPurchaseOrderStatus.DRAFT);
}

function canDelete(order: MaterialPurchaseOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPurchaseOrderStatus.DRAFT)
  ]);
}

function canSubmit(order: MaterialPurchaseOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPurchaseOrderStatus.DRAFT)
  ]);
}

function canRevoke(order: MaterialPurchaseOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPurchaseOrderStatus.EFFECTIVE)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke
};
