import type {Customer} from "@/application/api/customerApi.ts";

export default {

  canEdit(customer: Customer) {
    return true;
  },

  canDelete(customer: Customer) {
    return !!customer?.id;
  },

  canSubmit(customer: Customer) {
    return !!customer?.id && customer?.status === "DRAFT";
  },
};



