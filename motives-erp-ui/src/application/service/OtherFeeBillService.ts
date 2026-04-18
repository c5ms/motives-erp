import type { OtherFeeBillDto } from "@/application/model/dto/OtherFeeBillDto.ts";
import OtherFeeBillStatus  from "@/application/model/enums/OtherFeeBillStatus.ts";

const OtherFeeBillService = {
  canEdit(row?: OtherFeeBillDto | null) {
    if (!row) return false;
    return row.status === OtherFeeBillStatus.DRAFT.name;
  },

  canDelete(row?: OtherFeeBillDto | null) {
    return OtherFeeBillService.canEdit(row);
  },

  canSubmit(row?: OtherFeeBillDto | null) {
    if (!row) return false;
    return row.status === OtherFeeBillStatus.DRAFT.name;
  },
};

export default OtherFeeBillService;

