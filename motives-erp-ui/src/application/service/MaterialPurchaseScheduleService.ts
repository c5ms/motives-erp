import type { MaterialPurchaseScheduleDto } from "@/application/model/dto/MaterialPurchaseScheduleDto"
import MaterialPurchaseScheduleStatus from "@/application/model/enums/MaterialPurchaseScheduleStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(purchaseSchedule: MaterialPurchaseScheduleDto) {
  return allTrue([
    isExisting(purchaseSchedule.id),
    isExisting(purchaseSchedule.requestId),
    isStatusEqual(purchaseSchedule.status, MaterialPurchaseScheduleStatus.CONTRACT_PENDING.name)
  ]);
}

function canDelete(purchaseSchedule: MaterialPurchaseScheduleDto) {
  return allTrue([
    isExisting(purchaseSchedule.id),
    isStatusEqual(purchaseSchedule.status, MaterialPurchaseScheduleStatus.CONTRACT_PENDING.name)
  ]);
}

export default {
  canEdit,
  canDelete,
};

