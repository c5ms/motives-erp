import type { FactoryDto } from "@/application/model/dto/FactoryDto"
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(factory: FactoryDto) {
  return allTrue([
    isExisting(factory.id),
    isStatusEqual(factory.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(factory: FactoryDto) {
  return true;
}

function canDisable(factory: FactoryDto) {
  return allTrue([
    isExisting(factory.id),
    isStatusEqual(factory.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(factory: FactoryDto) {
  return allTrue([
    isExisting(factory.id),
    isStatusEqual(factory.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(factory: FactoryDto) {
  return allTrue([
    isExisting(factory.id),
    isStatusEqual(factory.status, PartnerStatus.DRAFT)
  ]);
}

export default {
  canDelete,
  canEdit,
  canDisable,
  canEnable,
  canSubmit,
};
