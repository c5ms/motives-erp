import type materialPurchaseOrderDto from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(order: materialPurchaseOrderDto) {
  return isStatusEqual(order?.status, MaterialPurchaseOrderStatus.DRAFT);
}

function canDelete(order: materialPurchaseOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPurchaseOrderStatus.DRAFT)
  ]);
}

function canSubmit(order: materialPurchaseOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, MaterialPurchaseOrderStatus.DRAFT)
  ]);
}

function canRevoke(order: materialPurchaseOrderDto) {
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
