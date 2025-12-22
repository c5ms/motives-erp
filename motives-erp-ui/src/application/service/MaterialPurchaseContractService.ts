import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto";
import MaterialPurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";

export default {

  canEdit(contract: MaterialPurchaseContractDto) {
    if (!contract?.id || !contract?.status) {
      return false;
    }
    return contract.status === MaterialPurchaseContractStatus.PENDING.name || contract.status === MaterialPurchaseContractStatus.DRAFT.name;
  },

  canSubmit(contract: MaterialPurchaseContractDto, order: MaterialPurchaseOrderDto) {
    if (!contract?.id || !contract?.status || !order?.status) {
      return false;
    }
    return contract.status === MaterialPurchaseContractStatus.DRAFT.name && order.status === MaterialPurchaseOrderStatus.EFFECTIVE.name;
  },

  canRevoke(contract: MaterialPurchaseContractDto) {
    if (!contract?.id || !contract?.status) {
      return false;
    }
    return contract.status === MaterialPurchaseContractStatus.EFFECTIVE.name;
  },

  canRegenerateContract(contract: MaterialPurchaseContractDto) {
    if (!contract?.id || !contract?.status) {
      return false;
    }
    return contract.status !== MaterialPurchaseContractStatus.EFFECTIVE.name;
  },
};

