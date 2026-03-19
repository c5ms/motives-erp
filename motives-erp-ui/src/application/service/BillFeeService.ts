import type { BillFeeDto } from "@/application/model/dto/BillFeeDto.ts";
import BillFeeStatus  from "@/application/model/enums/BillFeeStatus.ts";

const BillFeeService = {
  canEdit(row?: BillFeeDto | null) {
    if (!row) return false;
    return row.status === BillFeeStatus.DRAFT.name;
  },

  canDelete(row?: BillFeeDto | null) {
    return BillFeeService.canEdit(row);
  },

  canSubmit(row?: BillFeeDto | null) {
    if (!row) return false;
    return row.status === BillFeeStatus.DRAFT.name;
  },
};

export default BillFeeService;

