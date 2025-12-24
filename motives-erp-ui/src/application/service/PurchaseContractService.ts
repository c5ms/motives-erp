import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";

export default {
  canEdit(contract: PurchaseContractDto) {
    return !!contract?.id && (contract.status === PurchaseContractStatus.DRAFT.name || contract.status === PurchaseContractStatus.REVOKED.name);
  },

  canDelete(contract: PurchaseContractDto) {
    return !!contract?.id && (contract.status === PurchaseContractStatus.DRAFT.name || contract.status === PurchaseContractStatus.REVOKED.name);
  },

  canSubmit(contract: PurchaseContractDto) {
    return !!contract?.id && (contract.status === PurchaseContractStatus.DRAFT.name || contract.status === PurchaseContractStatus.REVOKED.name);
  },

  canRevoke(contract: PurchaseContractDto) {
    return !!contract?.id && contract.status === PurchaseContractStatus.EFFECTIVE.name;
  },

  canRegenerateContract(contract: PurchaseContractDto) {
    return !!contract?.id && (contract.status === PurchaseContractStatus.DRAFT.name || contract.status === PurchaseContractStatus.REVOKED.name);
  },
};

