import type MaterialPriceDto from "@/application/model/dto/MaterialPriceDto.ts";
import MaterialPriceStatus from "@/application/model/enums/MaterialPriceStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canSubmit(price: MaterialPriceDto) {
  return allTrue([
    isExisting(price.id),
    isStatusEqual(price.status, MaterialPriceStatus.DRAFT.name)
  ]);
}

function canDelete(price: MaterialPriceDto) {
  return allTrue([
    isExisting(price.id),
    isStatusEqual(price.status, MaterialPriceStatus.DRAFT.name)
  ]);
}

export default {
  canSubmit,
  canDelete,
};
