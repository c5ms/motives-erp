import type {Customer} from "@/application/api/customerApi.ts";
import {PartnerStatus} from "@/application/common/enums.ts";

export default {

  canEdit(customer: Customer) {
    return true;
  },

  canDelete(customer: Customer) {
    return !!customer.id && customer.status === PartnerStatus.DRAFT;
  },

  canSubmit(customer: Customer) {
    return !!customer?.id && customer?.status === PartnerStatus.DRAFT;
  },

  canEnable(customer: Customer) {
    return !!customer?.id && customer?.status === PartnerStatus.DISABLED;
  },

  canDisable(customer: Customer) {
    return !!customer?.id && customer?.status === PartnerStatus.ENABLED;
  },
};



