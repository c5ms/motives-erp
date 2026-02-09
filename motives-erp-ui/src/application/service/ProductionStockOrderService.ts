import type ProductionStockOrderDto from "@/application/model/dto/ProductionStockOrderDto.ts";
import ProductionStockOrderStatus from "@/application/model/enums/ProductionStockOrderStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canSubmit(remain: ProductionStockOrderDto) {
  return allTrue([
    isExisting(remain?.id),
    (isStatusEqual(remain?.status, ProductionStockOrderStatus.PENDING.name)
      || isStatusEqual(remain?.status, ProductionStockOrderStatus.REVOKED.name))
  ]);
}

function canRevoke(remain: ProductionStockOrderDto) {
  return allTrue([
    isExisting(remain?.id),
    isStatusEqual(remain?.status, ProductionStockOrderStatus.COMPLETED.name)
  ]);
}

function canDelete(remain: ProductionStockOrderDto) {
  return allTrue([
    isExisting(remain?.id),
    (isStatusEqual(remain?.status, ProductionStockOrderStatus.PENDING.name)
      || isStatusEqual(remain?.status, ProductionStockOrderStatus.REVOKED.name))
  ]);
}

export default {
  canSubmit,
  canRevoke,
  canDelete,
};
