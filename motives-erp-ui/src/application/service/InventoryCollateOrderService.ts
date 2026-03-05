import type {InventoryCollateOrderDto} from "@/application/model/dto/InventoryCollateOrderDto";
import {isExisting} from "@/framework/util/Checks.ts";
import InventoryCollateOrderStatus from "@/application/model/enums/InventoryCollateOrderStatus.ts";

function canDelete(order: InventoryCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === InventoryCollateOrderStatus.DRAFT.name;
}

function canSubmit(order: InventoryCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === InventoryCollateOrderStatus.DRAFT.name;
}

function canComplete(order: InventoryCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === InventoryCollateOrderStatus.ONGOING.name;
}

function canEdit(order: InventoryCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === InventoryCollateOrderStatus.DRAFT.name || order.status === InventoryCollateOrderStatus.REFUSE.name;
}

function shouldShowCompleted(order: InventoryCollateOrderDto) {
  return order.status === InventoryCollateOrderStatus.ONGOING.name;
}

export default {
  canDelete,
  canSubmit,
  canComplete,
  canEdit,
  shouldShowCompleted,
};
