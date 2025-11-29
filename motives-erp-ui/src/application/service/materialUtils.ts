import type {MaterialDto} from "@/application/model/dto/MaterialDto.ts";

import {MaterialStatus} from "@/application/model/enum/MaterialStatus.ts";

export default {

  canDelete(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.DRAFT;
  },

  canEdit(material: MaterialDto) {
    return true;
  },

  canSubmit(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.DRAFT;
  },

  canEnable(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.DISABLED;
  },

  canDisable(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.ENABLED;
  },

}

