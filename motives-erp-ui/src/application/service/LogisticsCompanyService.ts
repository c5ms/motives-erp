import type LogisticsCompanyDto from "@/application/model/dto/LogisticsCompanyDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(logisticsCompany: LogisticsCompanyDto) {
  return allTrue([
    isExisting(logisticsCompany.id),
    isStatusEqual(logisticsCompany.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(logisticsCompany: LogisticsCompanyDto) {
  return true;
}

function canDisable(logisticsCompany: LogisticsCompanyDto) {
  return allTrue([
    isExisting(logisticsCompany.id),
    isStatusEqual(logisticsCompany.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(logisticsCompany: LogisticsCompanyDto) {
  return allTrue([
    isExisting(logisticsCompany.id),
    isStatusEqual(logisticsCompany.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(logisticsCompany: LogisticsCompanyDto) {
  return allTrue([
    isExisting(logisticsCompany.id),
    isStatusEqual(logisticsCompany.status, PartnerStatus.DRAFT)
  ]);
}

export default {
  canDelete,
  canEdit,
  canDisable,
  canEnable,
  canSubmit,
};
