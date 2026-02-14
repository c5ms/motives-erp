import type WarehouseDto from "@/application/model/dto/WarehouseDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(warehouse: WarehouseDto) {
  return allTrue([
    isExisting(warehouse.id),
    isStatusEqual(warehouse.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(warehouse: WarehouseDto) {
  return true;
}

function canDisable(warehouse: WarehouseDto) {
  return allTrue([
    isExisting(warehouse.id),
    isStatusEqual(warehouse.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(warehouse: WarehouseDto) {
  return allTrue([
    isExisting(warehouse.id),
    isStatusEqual(warehouse.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(warehouse: WarehouseDto) {
  return allTrue([
    isExisting(warehouse.id),
    isStatusEqual(warehouse.status, PartnerStatus.DRAFT)
  ]);
}

export default {
  canDelete,
  canEdit,
  canDisable,
  canEnable,
  canSubmit,
};
