import type {Supplier} from "@/application/api/supplierApi";
import {PartnerStatus} from "@/application/common/enums";

export default {

  canDelete(supplier: Supplier) {
    return !!supplier.id;
  },

  canEdit(supplier: Supplier) {
    return true;
  },

  canDisable(supplier: Supplier) {
    return !!supplier.id && !supplier.isDisabled;
  },

  canEnable(supplier: Supplier) {
    return !!supplier.id && !!supplier.isDisabled;
  },

  canSubmit(supplier: Supplier) {
    return !!supplier.id && supplier.status === PartnerStatus.DRAFT && !supplier.isDisabled;
  },

}

