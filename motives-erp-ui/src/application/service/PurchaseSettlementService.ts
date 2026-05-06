import PurchaseSettlementStatus from '@/application/model/enums/PurchaseSettlementStatus';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';

const PurchaseSettlementService = {
  canEdit(dto: PurchaseSettlementDto | undefined | null): boolean {
    if (!dto) return false;
    return dto.status === PurchaseSettlementStatus.DRAFT.name || dto.status === PurchaseSettlementStatus.CANCELED.name;
  },

  canSubmit(dto: PurchaseSettlementDto | undefined | null): boolean {
    if (!dto) return false;
    return dto.status === PurchaseSettlementStatus.DRAFT.name || dto.status === PurchaseSettlementStatus.CANCELED.name;
  },

  canRevoke(dto: PurchaseSettlementDto | undefined | null): boolean {
    if (!dto) return false;
    return dto.status === PurchaseSettlementStatus.EFFECTIVE.name;
  },
};

export default PurchaseSettlementService;
