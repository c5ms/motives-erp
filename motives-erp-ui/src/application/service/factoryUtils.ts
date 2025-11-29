import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";

import {PartnerStatus} from "@/application/model/enum/PartnerStatus.ts";

export default {

  canDelete(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.DRAFT;
  },

  canEdit(factory: FactoryDto) {
    return true;
  },

  canDisable(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.ENABLED;
  },

  canEnable(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.DISABLED;
  },

  canSubmit(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.DRAFT;
  },

}

