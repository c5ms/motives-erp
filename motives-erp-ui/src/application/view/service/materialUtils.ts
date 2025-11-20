import type {MaterialDto as Material} from "@/application/api/materialApi.ts";
import {MaterialStatus} from "@/application/common/enums.ts";

export default {

  canDelete(material: Material) {
    return !!material.id && material.status === MaterialStatus.DRAFT;
  },

  canEdit(material: Material) {
    return true;
  },

  canSubmit(material: Material) {
    return !!material.id && material.status === MaterialStatus.DRAFT;
  },

  canEnable(material: Material) {
    return !!material.id && material.status === MaterialStatus.DISABLED;
  },

  canDisable(material: Material) {
    return !!material.id && material.status === MaterialStatus.ENABLED;
  },

}

