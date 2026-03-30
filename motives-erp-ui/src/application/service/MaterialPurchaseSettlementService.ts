import MaterialPurchaseSettlementStatus from "@/application/model/enums/MaterialPurchaseSettlementStatus";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";

const MaterialPurchaseSettlementService = {
  canEdit(dto: MaterialPurchaseSettlementDto | undefined | null): boolean {
    if (!dto) return false;
    return dto.status === MaterialPurchaseSettlementStatus.DRAFT.name
      || dto.status === MaterialPurchaseSettlementStatus.CANCELED.name;
  },

  canSubmit(dto: MaterialPurchaseSettlementDto | undefined | null): boolean {
    if (!dto) return false;
    return dto.status === MaterialPurchaseSettlementStatus.DRAFT.name
      || dto.status === MaterialPurchaseSettlementStatus.CANCELED.name;
  },

  canRevoke(dto: MaterialPurchaseSettlementDto | undefined | null): boolean {
    if (!dto) return false;
    return dto.status === MaterialPurchaseSettlementStatus.EFFECTIVE.name;
  },
};

export default MaterialPurchaseSettlementService;