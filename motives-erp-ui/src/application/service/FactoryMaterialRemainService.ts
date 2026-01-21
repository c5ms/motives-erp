import type FactoryMaterialRemainDto from "@/application/model/dto/FactoryMaterialRemainDto.ts";
import FactoryMaterialRemainStatus from "@/application/model/enums/FactoryMaterialRemainStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canSubmit(remain: FactoryMaterialRemainDto) {
  return allTrue([
    isExisting(remain?.id),
    (isStatusEqual(remain?.status, FactoryMaterialRemainStatus.PENDING.name)
      || isStatusEqual(remain?.status, FactoryMaterialRemainStatus.REVOKED.name))
  ]);
}

function canRevoke(remain: FactoryMaterialRemainDto) {
  return allTrue([
    isExisting(remain?.id),
    isStatusEqual(remain?.status, FactoryMaterialRemainStatus.COMPLETED.name)
  ]);
}

function canDelete(remain: FactoryMaterialRemainDto) {
  return allTrue([
    isExisting(remain?.id),
    (isStatusEqual(remain?.status, FactoryMaterialRemainStatus.PENDING.name)
      || isStatusEqual(remain?.status, FactoryMaterialRemainStatus.REVOKED.name))
  ]);
}

export default {
  canSubmit,
  canRevoke,
  canDelete,
};
