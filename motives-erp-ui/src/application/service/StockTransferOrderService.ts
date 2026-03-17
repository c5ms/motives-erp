import { allTrue, isExisting, isStatusEqual, isStatusIn } from "@/framework/util/Checks.ts";
import type { StockTransferOrderDto } from "@/application/model/dto/StockTransferOrderDto.ts";
import StockTransferOrderStatus from "@/application/model/enums/StockTransferOrderStatus.ts";

function canEdit(order: StockTransferOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusIn(order?.status, [StockTransferOrderStatus.DRAFT, StockTransferOrderStatus.REVOKED]),
  ]);
}

function canConfirm(order: StockTransferOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusIn(order?.status, [StockTransferOrderStatus.DRAFT, StockTransferOrderStatus.REVOKED]),
  ]);
}

function canRevoke(order: StockTransferOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, StockTransferOrderStatus.EFFECTIVE),
  ]);
}

function canDelete(order: StockTransferOrderDto) {
  return allTrue([
    isExisting(order?.id),
    isStatusEqual(order?.status, StockTransferOrderStatus.DRAFT),
  ]);
}

export default {
  canEdit,
  canConfirm,
  canRevoke,
  canDelete,
};
