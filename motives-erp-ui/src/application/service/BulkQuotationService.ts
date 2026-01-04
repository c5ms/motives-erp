import type BulkQuotationDto from "@/application/model/dto/BulkQuotationDto.ts";
import QuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";
import {allTrue, anyTrue, isExisting, isEmpty, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(quotation: BulkQuotationDto) {
  return anyTrue([
    isEmpty(quotation.status),
    isStatusEqual(quotation.status, QuotationStatus.DRAFT)
  ]);
}

function canDelete(quotation: BulkQuotationDto) {
  return allTrue([
    isExisting(quotation.id),
    anyTrue([
      isEmpty(quotation.status),
      isStatusEqual(quotation.status, QuotationStatus.DRAFT)
    ])
  ]);
}

function canSubmit(quotation: BulkQuotationDto) {
  return allTrue([
    isExisting(quotation.id),
    isStatusEqual(quotation.status, QuotationStatus.DRAFT)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
};
