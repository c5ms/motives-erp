import type { MaterialDto } from "@/application/model/dto/MaterialDto"
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(material: MaterialDto) {
  return allTrue([
    isExisting(material.id),
    isStatusEqual(material.status, MaterialStatus.DRAFT)
  ]);
}

function canEdit(material: MaterialDto) {
  return true;
}

function canSubmit(material: MaterialDto) {
  return allTrue([
    isExisting(material.id),
    isStatusEqual(material.status, MaterialStatus.DRAFT)
  ]);
}

function canEnable(material: MaterialDto) {
  return allTrue([
    isExisting(material.id),
    isStatusEqual(material.status, MaterialStatus.DISABLED)
  ]);
}

function canDisable(material: MaterialDto) {
  return allTrue([
    isExisting(material.id),
    isStatusEqual(material.status, MaterialStatus.ENABLED)
  ]);
}

export default {
  canDelete,
  canEdit,
  canSubmit,
  canEnable,
  canDisable,
};
