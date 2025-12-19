import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto";
import type {ProductionOrderDto} from "@/application/model/dto/ProductionOrderDto";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import ProductionOrderStatus from "@/application/model/enums/ProductionOrderStatus.ts";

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

  canSubmitWithOrder(contract: ProductionContractDto, order: ProductionOrderDto) {
    return !!contract?.id && contract.status === ProductionContractStatus.DRAFT.name && order?.status === ProductionOrderStatus.EFFECTIVE.name;
  },

  canRegenerateContract(contract: ProductionContractDto) {
    return !!contract?.id && (contract.status === ProductionContractStatus.DRAFT.name || contract.status === ProductionContractStatus.REVOKED.name);
  },
};
