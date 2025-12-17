import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";

export default {

  canEdit(contract: ProductionContractDto) {
    return !!contract?.id && (contract.status === ProductionContractStatus.PENDING.name || contract.status === ProductionContractStatus.DRAFT.name);
  },

  canSubmit(contract: ProductionContractDto) {
    return !!contract?.id && contract.status === ProductionContractStatus.DRAFT.name;
  },

  canRevoke(contract: ProductionContractDto) {
    return !!contract?.id && contract.status === ProductionContractStatus.SUBMITTED.name;
  },
};
