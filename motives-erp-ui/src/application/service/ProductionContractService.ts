import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";

export default {
  canEdit(contract: ProductionContractDto) {
    return !!contract?.id && (contract.status === ProductionContractStatus.DRAFT.name || contract.status === ProductionContractStatus.REVOKED.name);
  },

  canDelete(contract: ProductionContractDto) {
    return !!contract?.id && (contract.status === ProductionContractStatus.DRAFT.name || contract.status === ProductionContractStatus.REVOKED.name);
  },

  canSubmit(contract: ProductionContractDto) {
    return !!contract?.id && (contract.status === ProductionContractStatus.DRAFT.name || contract.status === ProductionContractStatus.REVOKED.name);
  },

  canRevoke(contract: ProductionContractDto) {
    return !!contract?.id && contract.status === ProductionContractStatus.EFFECTIVE.name;
  },

  canRegenerateContract(contract: ProductionContractDto) {
    return !!contract?.id && (contract.status === ProductionContractStatus.DRAFT.name || contract.status === ProductionContractStatus.REVOKED.name);
  },
};
