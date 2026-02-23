import type {BulkQuotationDto} from "@/application/model/dto/BulkQuotationDto";
import BulkQuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";
import {allTrue, anyTrue, isExisting, isEmpty, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(quotation: BulkQuotationDto) {
  return anyTrue([isEmpty(quotation.status), isStatusEqual(quotation.status, BulkQuotationStatus.DRAFT.name)]);
}

function canDelete(quotation: BulkQuotationDto) {
  return allTrue([
    isExisting(quotation.id),
    anyTrue([isEmpty(quotation.status), isStatusEqual(quotation.status, BulkQuotationStatus.DRAFT.name)]),
  ]);
}

function canSubmit(quotation: BulkQuotationDto) {
  return allTrue([isExisting(quotation.id), isStatusEqual(quotation.status, BulkQuotationStatus.DRAFT.name)]);
}

function canRevoke(quotation: BulkQuotationDto) {
  return allTrue([isExisting(quotation.id), isStatusEqual(quotation.status, BulkQuotationStatus.EFFECTIVE.name)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
