import type { OtherFeeDto } from "@/application/model/dto/OtherFeeDto.ts";
import OtherFeeStatus  from "@/application/model/enums/OtherFeeStatus.ts";

const OtherFeeService = {
  canEdit(row?: OtherFeeDto | null) {
    if (!row) return false;
    return row.status === OtherFeeStatus.DRAFT.name;
  },

  canDelete(row?: OtherFeeDto | null) {
    return OtherFeeService.canEdit(row);
  },

  canSubmit(row?: OtherFeeDto | null) {
    if (!row) return false;
    return row.status === OtherFeeStatus.DRAFT.name;
  },
};

export default OtherFeeService;

