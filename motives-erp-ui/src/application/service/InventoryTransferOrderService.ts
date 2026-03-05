import type { InventoryTransferOrderDto } from "@/application/model/dto/InventoryTransferOrderDto";
import {isExisting} from "@/framework/util/Checks.ts";
import InventoryTransferOrderStatus from "@/application/model/enums/InventoryTransferOrderStatus.ts";

function canDelete(transfer: InventoryTransferOrderDto) {
  if (!isExisting(transfer.id)) {
    return false;
  }
  
  // 只有草稿状态才能删除
  return transfer.status === InventoryTransferOrderStatus.DRAFT.name;
}

function canSubmit(transfer: InventoryTransferOrderDto) {
  if (!isExisting(transfer.id)) {
    return false;
  }
  
  // 只有草稿状态才能提交
  return transfer.status === InventoryTransferOrderStatus.DRAFT.name;
}

function canComplete(transfer: InventoryTransferOrderDto) {
  if (!isExisting(transfer.id)) {
    return false;
  }
  
  // 只有执行中状态才能完成
  return transfer.status === InventoryTransferOrderStatus.ONGOING.name;
}

function canEdit(transfer: InventoryTransferOrderDto) {
  if (!isExisting(transfer.id)) {
    return false;
  }
  
  // 只有草稿状态才能编辑
  return transfer.status === InventoryTransferOrderStatus.DRAFT.name;
}

function shouldShowCompleted(transfer: InventoryTransferOrderDto) {
  return transfer.status === InventoryTransferOrderStatus.ONGOING.name;
}

export default {
  canDelete,
  canSubmit,
  canEdit,
  shouldShowCompleted,
};
