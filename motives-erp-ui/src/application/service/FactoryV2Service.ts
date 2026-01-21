import type FactoryV2Dto from "@/application/model/dto/FactoryV2Dto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(factory: FactoryV2Dto) {
  return allTrue([
    isExisting(factory.id),
    isStatusEqual(factory.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(factory: FactoryV2Dto) {
  return true;
}

function canDisable(factory: FactoryV2Dto) {
  return allTrue([
    isExisting(factory.id),
    isStatusEqual(factory.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(factory: FactoryV2Dto) {
  return allTrue([
    isExisting(factory.id),
    isStatusEqual(factory.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(factory: FactoryV2Dto) {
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
