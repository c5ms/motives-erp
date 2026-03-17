import type { MaterialTransferDto } from "@/application/model/dto/MaterialTransferDto";
import { isExisting } from "@/framework/util/Checks.ts";

function canDelete(transfer: MaterialTransferDto) {
  if (!isExisting(transfer.id)) {
    return false;
  }
  // 已收料的调拨计划不能删除
  if (transfer.transferStatus === "ORDER_EFFECTIVE") {
    return false;
  }
  return true;
}

export default {
  canDelete,
};
