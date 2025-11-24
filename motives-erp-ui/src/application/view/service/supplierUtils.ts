import type {Supplier} from "@/application/api/supplierApi.ts";
import {PartnerStatus} from "@/application/common/enums";

export default {

  canDelete(supplier: Supplier) {
    return !!supplier.id && supplier.status === PartnerStatus.DRAFT;
  },

  canEdit(supplier: Supplier) {
    return true;
  },

  canDisable(supplier: Supplier) {
    return !!supplier.id && supplier.status === PartnerStatus.ENABLED;
  },

  canEnable(supplier: Supplier) {
    return !!supplier.id && supplier.status === PartnerStatus.DISABLED;
  },

  canSubmit(supplier: Supplier) {
    return !!supplier.id && supplier.status === PartnerStatus.DRAFT;
  },

}

