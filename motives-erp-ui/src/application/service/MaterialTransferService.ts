import type { MaterialTransferDto } from "@/application/model/dto/MaterialTransferDto";
import {isExisting} from "@/framework/util/Checks.ts";
import InventoryTransferOrderStatus from "@/application/model/enums/InventoryTransferOrderStatus.ts";

function canDelete(transfer: MaterialTransferDto) {
  if (!isExisting(transfer.id)) {
    return false;
  }
  
  // 已完成的数据不能删除
  if (transfer.inventoryTransferOrderStatus === InventoryTransferOrderStatus.COMPLETED.name) {
    return false;
  }
  
  return true;
}

export default {
  canDelete,
};
