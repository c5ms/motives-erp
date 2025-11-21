import type {Factory} from "@/application/api/factoryApi.ts";
import {PartnerStatus} from "@/application/common/enums";

export default {

  canDelete(factory: Factory) {
    return !!factory.id && factory.status === PartnerStatus.DRAFT;
  },

  canEdit(factory: Factory) {
    return true;
  },

  canDisable(factory: Factory) {
    return !!factory.id && factory.status === PartnerStatus.ENABLED;
  },

  canEnable(factory: Factory) {
    return !!factory.id && factory.status === PartnerStatus.DISABLED;
  },

  canSubmit(factory: Factory) {
    return !!factory.id && factory.status === PartnerStatus.DRAFT;
  },

}

