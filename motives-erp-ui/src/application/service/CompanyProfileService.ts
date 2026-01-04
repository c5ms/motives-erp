import type CompanyProfileDto from "@/application/model/dto/CompanyProfileDto.ts";
import CompanyProfileStatus from "@/application/model/enums/CompanyProfileStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(companyProfile: CompanyProfileDto) {
  return allTrue([
    isExisting(companyProfile.id),
    isStatusEqual(companyProfile.status, CompanyProfileStatus.DRAFT)
  ]);
}

function canEdit(companyProfile: CompanyProfileDto) {
  return true;
}

function canSubmit(companyProfile: CompanyProfileDto) {
  return allTrue([
    isExisting(companyProfile.id),
    isStatusEqual(companyProfile.status, CompanyProfileStatus.DRAFT)
  ]);
}

function canEnable(companyProfile: CompanyProfileDto) {
  return allTrue([
    isExisting(companyProfile.id),
    isStatusEqual(companyProfile.status, CompanyProfileStatus.DISABLED)
  ]);
}

function canDisable(companyProfile: CompanyProfileDto) {
  return allTrue([
    isExisting(companyProfile.id),
    isStatusEqual(companyProfile.status, CompanyProfileStatus.ENABLED)
  ]);
}

export default {
  canDelete,
  canEdit,
  canSubmit,
  canEnable,
  canDisable,
};
